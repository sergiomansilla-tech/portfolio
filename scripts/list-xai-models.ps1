# Lista los IDs de modelos disponibles para tu cuenta de xAI (no imprime la clave).
# Requiere XAI_API_KEY en el entorno. Luego elegi uno y definilo en XAI_MODEL.
if (-not $env:XAI_API_KEY) { Write-Host '[ERROR] Define primero XAI_API_KEY en esta sesion.' -ForegroundColor Red; exit 1 }
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
try {
    $r = Invoke-RestMethod -Uri 'https://api.x.ai/v1/models' -Headers @{ Authorization = "Bearer $($env:XAI_API_KEY)" } -TimeoutSec 30
    $r.data | ForEach-Object { $_.id } | Sort-Object
} catch {
    $code = if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { 0 }
    Write-Host "[ERROR] No se pudo listar modelos (HTTP $code). Revisa la clave y la conexion." -ForegroundColor Red
    exit 1
}
