# Detiene el Tomcat local iniciado con start-local.ps1.
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$catalinaHome = $env:CATALINA_HOME
if (-not $catalinaHome -or -not (Test-Path (Join-Path $catalinaHome 'bin\shutdown.bat'))) {
    $cand = Get-ChildItem (Join-Path $root '.tools\apache-tomcat-10.1*') -Directory -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($cand) { $catalinaHome = $cand.FullName } else { Write-Host '[ERROR] No se encontro Tomcat.' -ForegroundColor Red; exit 1 }
}
$env:CATALINA_HOME = $catalinaHome
if (-not $env:JAVA_HOME) { $j = Get-Command java -ErrorAction SilentlyContinue; if ($j) { $env:JAVA_HOME = Split-Path -Parent (Split-Path -Parent $j.Source) } }
& (Join-Path $catalinaHome 'bin\shutdown.bat')
$libre = $false
for ($i = 0; $i -lt 10; $i++) {
    Start-Sleep -Seconds 1
    $busy = Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue
    if (-not $busy) { $libre = $true; break }
}
if ($libre) {
    Write-Host '[OK] Tomcat detenido y puerto 8080 liberado.' -ForegroundColor Green
} else {
    Write-Host '[AVISO] Orden de apagado enviada, pero el puerto 8080 sigue ocupado. Cerra la ventana de Tomcat manualmente si sigue abierta.' -ForegroundColor Yellow
}
