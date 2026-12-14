$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot
if (Test-Path .env) { Write-Host "Se conserva el archivo .env existente"; exit 0 }
$bytes = New-Object byte[] 64
$generator = [System.Security.Cryptography.RandomNumberGenerator]::Create()
try { $generator.GetBytes($bytes) } finally { $generator.Dispose() }
$key = [BitConverter]::ToString($bytes).Replace("-", "")
$content = (Get-Content .env.example -Raw).Replace("JWT_SECRET=", "JWT_SECRET=$key")
[IO.File]::WriteAllText((Join-Path $PSScriptRoot ".env"), $content, [Text.UTF8Encoding]::new($false))
Write-Host "Configuracion local creada."
