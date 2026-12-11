# ============================================================
# package-windows.ps1
# Genera el fat JAR, la app-image (.exe) y el instalador MSI.
#
# Uso (desde la raiz del proyecto):
#   powershell -ExecutionPolicy Bypass -File scripts/package-windows.ps1
#
# Requisitos:
#   - JDK 21 (con jpackage)
#   - Maven
#   - WiX Toolset 3.x (para el MSI)
# ============================================================

$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent $PSScriptRoot
Set-Location $ProjectRoot

$Version = "1.1.0"
$AppName = "CineKinal"
$Vendor = "Gustavo Barillas"
$MainJar = "aplicacion-cine-solitario-gb2026256-$Version.jar"
$MainClass = "org.cinekinal.system.Launcher"
$Description = "Sistema de Administracion Cinematografica"
$IconFile = "scripts\cine_kinal_logo.ico"

# Limpieza previa: jpackage marca la app-image como solo lectura y
# mvn clean falla al reempaquetar. Se liberan y eliminan los dist.
foreach ($dir in @("target\dist", "target\dist-msi")) {
    if (Test-Path $dir) {
        Get-ChildItem $dir -Recurse -Force -ErrorAction SilentlyContinue | ForEach-Object {
            try { $_.IsReadOnly = $false } catch {}
        }
        Remove-Item $dir -Recurse -Force -ErrorAction SilentlyContinue
    }
}

Write-Host "== 1/5 Compilando y generando fat JAR ==" -ForegroundColor Cyan
mvn -B clean package -DskipTests

Write-Host "== 2/5 Preparando entrada de jpackage ==" -ForegroundColor Cyan
$InputDir = "target\package-input"
if (Test-Path $InputDir) { Remove-Item $InputDir -Recurse -Force }
New-Item -ItemType Directory -Path $InputDir | Out-Null
Copy-Item "target\$MainJar" $InputDir

Write-Host "== 3/5 Localizando jpackage y WiX ==" -ForegroundColor Cyan
$Jpackage = $null
if ($env:JAVA_HOME) {
    $candidate = Join-Path $env:JAVA_HOME "bin\jpackage.exe"
    if (Test-Path $candidate) { $Jpackage = $candidate }
}
if (-not $Jpackage) {
    $candidate = "C:\Program Files\Java\jdk-21\bin\jpackage.exe"
    if (Test-Path $candidate) { $Jpackage = $candidate }
}
if (-not $Jpackage) {
    throw "No se encontro jpackage.exe. Instala JDK 21 y define JAVA_HOME."
}

$WixBin = "C:\Program Files (x86)\WiX Toolset v3.14\bin"
if (Test-Path $WixBin) {
    $env:Path = "$WixBin;$env:Path"
    Write-Host "WiX encontrado en $WixBin"
} else {
    Write-Warning "WiX Toolset no encontrado; el MSI podria fallar."
}

Write-Host "== 4/5 Generando app-image (.exe) ==" -ForegroundColor Cyan
& $Jpackage `
    --type app-image `
    --name $AppName `
    --app-version $Version `
    --vendor $Vendor `
    --description $Description `
    --input $InputDir `
    --main-jar $MainJar `
    --main-class $MainClass `
    --icon $IconFile `
    --java-options "-Dglass.win.uiScale=1.0" `
    --java-options "-Dprism.order=sw" `
    --dest "target\dist\app-image"

Write-Host "== 5/5 Generando instalador MSI ==" -ForegroundColor Cyan
& $Jpackage `
    --type msi `
    --name $AppName `
    --app-version $Version `
    --vendor $Vendor `
    --description $Description `
    --input $InputDir `
    --main-jar $MainJar `
    --main-class $MainClass `
    --icon $IconFile `
    --java-options "-Dglass.win.uiScale=1.0" `
    --java-options "-Dprism.order=sw" `
    --dest "target\dist-msi" `
    --win-menu `
    --win-shortcut `
    --win-dir-chooser

Write-Host ""
Write-Host "== Artefactos generados ==" -ForegroundColor Green
Get-ChildItem "target\dist\app-image\$AppName" -Filter "*.exe" | Select-Object -ExpandProperty FullName
Get-ChildItem "target\dist-msi" -Filter "*.msi" | Select-Object -ExpandProperty FullName
