# Script para crear y poblar la base de datos KAYRO automáticamente
param(
    [string]$DbUser = "postgres",
    [string]$DbName = "kayro"
)

$ErrorActionPreference = "Stop"
$env:PGCLIENTENCODING = "UTF8"

# Si no está definida PGPASSWORD, pedirla de forma segura
if (-not $env:PGPASSWORD) {
    $securePass = Read-Host "Ingresa la contraseña de PostgreSQL para el usuario '$DbUser'" -AsSecureString
    $env:PGPASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringAuto(
        [Runtime.InteropServices.Marshal]::SecureStringToBSTR($securePass)
    )
}

Write-Host "1. Verificando/creando la base de datos '$DbName'..." -ForegroundColor Cyan
$exists = psql -U $DbUser -tAc "SELECT 1 FROM pg_database WHERE datname='$DbName'"
if ($exists -ne "1") {
    psql -U $DbUser -c "CREATE DATABASE $DbName;"
    Write-Host "   Base de datos '$DbName' creada." -ForegroundColor Green
} else {
    Write-Host "   La base de datos '$DbName' ya existe. Continuando..." -ForegroundColor Yellow
}

$scripts = @(
    "sql/01_schema.sql",
    "sql/02_data.sql",
    "sql/03_views.sql"
)

foreach ($script in $scripts) {
    Write-Host "2. Ejecutando $script..." -ForegroundColor Cyan
    psql -U $DbUser -d $DbName -v ON_ERROR_STOP=1 -f $script
}

Write-Host "`n¡Listo! Base de datos '$DbName' configurada correctamente." -ForegroundColor Green
