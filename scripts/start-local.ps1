# Compila, despliega en Apache Tomcat 10.1 local y espera a que la aplicacion responda.
# Uso:  powershell -ExecutionPolicy Bypass -File scripts\start-local.ps1 [-SkipBuild] [-SimulatedMode]
param([switch]$SkipBuild, [switch]$SimulatedMode, [int]$Port = 8080)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$tools = Join-Path $root '.tools'

function Fail($msg) { Write-Host "[ERROR] $msg" -ForegroundColor Red; exit 1 }
function Ok($msg)   { Write-Host "[OK] $msg" -ForegroundColor Green }
function Warn($msg) { Write-Host "[AVISO] $msg" -ForegroundColor Yellow }

# 1. Java 17+
$javaCmd = Get-Command java -ErrorAction SilentlyContinue
if (-not $javaCmd) { Fail 'No se encontro Java. Instala JDK 17 o superior (Temurin) y reabri PowerShell.' }
$verLine = (& cmd /c 'java -version 2>&1' | Select-Object -First 1)
if ($verLine -match '"(\d+)') { $major = [int]$Matches[1] } else { $major = 0 }
if ($major -lt 17) { Fail "Se requiere Java 17 o superior (detectado: $verLine)." }
Ok "Java $major detectado"
if (-not $env:JAVA_HOME) { $env:JAVA_HOME = Split-Path -Parent (Split-Path -Parent $javaCmd.Source) }

# 2. Maven
$mvn = $null
$mvnCmd = Get-Command mvn -ErrorAction SilentlyContinue
if ($mvnCmd) { $mvn = $mvnCmd.Source }
else {
    $cand = Get-ChildItem (Join-Path $tools 'apache-maven-*\bin\mvn.cmd') -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($cand) { $mvn = $cand.FullName }
}
if (-not $mvn -and -not $SkipBuild) { Fail 'No se encontro Maven. Ejecuta primero: scripts\setup-tools.ps1' }
if ($mvn) { Ok "Maven: $mvn" }

# 3. Tomcat
$catalinaHome = $env:CATALINA_HOME
if (-not $catalinaHome -or -not (Test-Path (Join-Path $catalinaHome 'bin\startup.bat'))) {
    $cand = Get-ChildItem (Join-Path $tools 'apache-tomcat-10.1*') -Directory -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($cand) { $catalinaHome = $cand.FullName } else { Fail 'No se encontro Tomcat 10.1. Ejecuta primero: scripts\setup-tools.ps1 (o define CATALINA_HOME).' }
}
$env:CATALINA_HOME = $catalinaHome
Ok "Tomcat: $catalinaHome"

# 4. Credenciales Firebase (obligatorias)
$cred = $env:GOOGLE_APPLICATION_CREDENTIALS
if (-not $cred) { Fail 'Falta la variable GOOGLE_APPLICATION_CREDENTIALS (ruta al JSON de la cuenta de servicio, fuera del repositorio).' }
if (-not (Test-Path $cred)) { Fail "GOOGLE_APPLICATION_CREDENTIALS apunta a un archivo que no existe: $cred" }
if ($cred.StartsWith($root, [StringComparison]::OrdinalIgnoreCase)) { Fail 'La credencial de Firebase no debe estar dentro del repositorio. Movela fuera de la carpeta del proyecto.' }
Ok 'GOOGLE_APPLICATION_CREDENTIALS configurada (fuera del repositorio)'

# 5. xAI / Modo simulado local
if ($env:XAI_API_KEY) {
    $env:AGENT_SIMULATED_MODE = ''
    $modeloActivo = if ($env:XAI_MODEL) { $env:XAI_MODEL } else { 'grok-4.3 (por defecto)' }
    Ok "xAI configurado (modelo: $modeloActivo)"
} elseif ($SimulatedMode -or ($env:AGENT_SIMULATED_MODE -and $env:AGENT_SIMULATED_MODE.Trim().ToLower() -eq 'true')) {
    $env:AGENT_SIMULATED_MODE = 'true'
    Warn 'MODO SIMULADO LOCAL activo (AGENT_SIMULATED_MODE=true): el chat responde localmente SIN conexion a Grok/xAI. No usar en produccion.'
} else {
    Warn 'XAI_API_KEY no definida: el portfolio funciona, pero el chat respondera 503. Usa -SimulatedMode para probar la UI del chat sin API Key.'
}

# 6. Puerto libre
$busy = Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue
if ($busy) { Fail "El puerto $Port ya esta en uso. Ejecuta scripts\stop-local.ps1 o cierra el proceso que lo usa." }

# 7. Compilar
if (-not $SkipBuild) {
    Write-Host 'Compilando y ejecutando pruebas (mvn clean package)...'
    Push-Location (Join-Path $root 'backend')
    try { & $mvn clean package; $code = $LASTEXITCODE } finally { Pop-Location }
    if ($code -ne 0) { Fail 'La compilacion o las pruebas fallaron. Revisa la salida de Maven.' }
    Ok 'WAR generado'
}
$war = Join-Path $root 'backend\target\portfolio.war'
if (-not (Test-Path $war)) { Fail "No existe $war. Ejecuta sin -SkipBuild." }

# 8. Desplegar
$webapps = Join-Path $catalinaHome 'webapps'
Remove-Item (Join-Path $webapps 'portfolio') -Recurse -Force -ErrorAction SilentlyContinue
Remove-Item (Join-Path $webapps 'portfolio.war') -Force -ErrorAction SilentlyContinue
Copy-Item $war (Join-Path $webapps 'portfolio.war')
Ok 'WAR copiado a webapps (contexto /portfolio)'

# 9. Iniciar Tomcat (hereda las variables de entorno de esta sesion)
Start-Process -FilePath (Join-Path $catalinaHome 'bin\startup.bat') -WorkingDirectory (Join-Path $catalinaHome 'bin')
Write-Host 'Esperando a que la aplicacion responda...'
$url = "http://localhost:$Port/portfolio/api/perfil"
$up = $false
for ($i = 0; $i -lt 60; $i++) {
    Start-Sleep -Seconds 2
    try { $r = Invoke-WebRequest -Uri $url -UseBasicParsing -TimeoutSec 5; if ($r.StatusCode -eq 200) { $up = $true; break } } catch { }
}
if (-not $up) { Fail "La aplicacion no respondio en 120 s. Revisa $catalinaHome\logs\catalina.*.log y localhost.*.log" }
Ok 'Aplicacion en linea y Firestore respondiendo (/api/perfil = 200)'
Write-Host ''
Write-Host "Abri en el navegador:  http://localhost:$Port/portfolio/" -ForegroundColor Cyan
Write-Host "Verificar todo:        powershell -ExecutionPolicy Bypass -File scripts\check-local.ps1"
Write-Host "Detener:               powershell -ExecutionPolicy Bypass -File scripts\stop-local.ps1"
