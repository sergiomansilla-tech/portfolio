# Descarga Apache Tomcat 10.1 y Apache Maven en <repo>\.tools (carpeta ignorada por Git).
# Uso:  powershell -ExecutionPolicy Bypass -File scripts\setup-tools.ps1
# Verifica SHA-512. Usa el CDN oficial y, si la version ya no esta, archive.apache.org.
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$tools = Join-Path $root '.tools'
New-Item -ItemType Directory -Force $tools | Out-Null
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12

$items = @(
    @{ Name = 'Tomcat 10.1.62'; Dir = 'apache-tomcat-10.1.62'; File = 'apache-tomcat-10.1.62-windows-x64.zip';
       Urls = @('https://dlcdn.apache.org/tomcat/tomcat-10/v10.1.62/bin/apache-tomcat-10.1.62-windows-x64.zip',
                'https://archive.apache.org/dist/tomcat/tomcat-10/v10.1.62/bin/apache-tomcat-10.1.62-windows-x64.zip') },
    @{ Name = 'Maven 3.9.16'; Dir = 'apache-maven-3.9.16'; File = 'apache-maven-3.9.16-bin.zip';
       Urls = @('https://dlcdn.apache.org/maven/maven-3/3.9.16/binaries/apache-maven-3.9.16-bin.zip',
                'https://archive.apache.org/dist/maven/maven-3/3.9.16/binaries/apache-maven-3.9.16-bin.zip') }
)

foreach ($item in $items) {
    $target = Join-Path $tools $item.Dir
    if (Test-Path $target) { Write-Host "[OK] $($item.Name) ya instalado en $target"; continue }
    $zip = Join-Path $tools $item.File
    $done = $false
    foreach ($url in $item.Urls) {
        Write-Host "Descargando $($item.Name) desde $url (puede tardar varios minutos)..."
        & curl.exe -L --fail -s -S -C - --retry 3 -o $zip $url
        if ($LASTEXITCODE -ne 0) { Write-Host '  fallo, probando siguiente origen...'; continue }
        $sumUrl = $url + '.sha512'
        $expected = ((& curl.exe -L --fail -s $sumUrl) -split '\s+')[0].Trim().ToLower()
        $actual = (Get-FileHash -Algorithm SHA512 $zip).Hash.ToLower()
        if ($expected -eq $actual) { $done = $true; break }
        Write-Host '  checksum SHA-512 invalido, probando siguiente origen...'
        Remove-Item $zip -Force
    }
    if (-not $done) { throw "No se pudo descargar y verificar $($item.Name)" }
    Expand-Archive -Path $zip -DestinationPath $tools -Force
    Remove-Item $zip -Force
    Write-Host "[OK] $($item.Name) instalado y verificado (SHA-512)."
}
Write-Host 'Listo. Siguiente paso: scripts\start-local.ps1'
