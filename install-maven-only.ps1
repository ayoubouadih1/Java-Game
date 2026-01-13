# Script d'installation de Maven seul
# Execute en tant qu'administrateur

Write-Host "=== Installation de Maven 3.9.12 ===" -ForegroundColor Cyan
Write-Host ""

# Verifier si on est administrateur
$isAdmin = ([Security.Principal.WindowsPrincipal] [Security.Principal.WindowsIdentity]::GetCurrent()).IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)

if (-not $isAdmin) {
    Write-Host "ATTENTION: Ce script doit etre execute en tant qu'administrateur" -ForegroundColor Yellow
    Write-Host "Clic droit sur PowerShell -> Executer en tant qu'administrateur" -ForegroundColor Yellow
    pause
    exit 1
}

# Verifier si Chocolatey est installe
$chocoInstalled = Get-Command choco -ErrorAction SilentlyContinue

if ($chocoInstalled) {
    Write-Host "Chocolatey detecte! Installation de Maven via Chocolatey..." -ForegroundColor Green
    Write-Host ""
    choco install maven -y
    Write-Host ""
    Write-Host "=== Maven installe avec succes ===" -ForegroundColor Green
    Write-Host "Redemarrez PowerShell et verifiez avec: mvn --version" -ForegroundColor Cyan
    pause
    exit 0
}

# Installation manuelle de Maven
Write-Host "Installation manuelle de Maven..." -ForegroundColor Yellow
Write-Host ""

$mavenVersion = "3.9.12"
$mavenUrl = "https://dlcdn.apache.org/maven/maven-3/$mavenVersion/binaries/apache-maven-$mavenVersion-bin.zip"
$downloadPath = "$env:TEMP\apache-maven-$mavenVersion-bin.zip"
$installPath = "C:\Program Files\Apache\maven"

Write-Host "Telechargement de Maven $mavenVersion..." -ForegroundColor Yellow
try {
    $ProgressPreference = 'SilentlyContinue'
    Invoke-WebRequest -Uri $mavenUrl -OutFile $downloadPath
    Write-Host "Telechargement termine!" -ForegroundColor Green
} catch {
    Write-Host "ERREUR lors du telechargement: $_" -ForegroundColor Red
    Write-Host "Telechargez manuellement depuis: https://maven.apache.org/download.cgi" -ForegroundColor Yellow
    pause
    exit 1
}

Write-Host ""
Write-Host "Extraction de Maven..." -ForegroundColor Yellow

# Creer le dossier d'installation
if (Test-Path $installPath) {
    Remove-Item -Path $installPath -Recurse -Force
}
New-Item -ItemType Directory -Path $installPath -Force | Out-Null

# Extraire le ZIP
Expand-Archive -Path $downloadPath -DestinationPath "C:\Program Files\Apache" -Force

# Renommer le dossier si necessaire
$extractedPath = "C:\Program Files\Apache\apache-maven-$mavenVersion"
if (Test-Path $extractedPath) {
    if (Test-Path $installPath) {
        Remove-Item -Path $installPath -Recurse -Force
    }
    Move-Item -Path $extractedPath -Destination $installPath -Force
}

Write-Host "Extraction terminee!" -ForegroundColor Green

# Ajouter au PATH
Write-Host ""
Write-Host "Ajout de Maven au PATH systeme..." -ForegroundColor Yellow

$mavenBinPath = "$installPath\bin"
$currentPath = [Environment]::GetEnvironmentVariable("Path", "Machine")

if ($currentPath -notlike "*$mavenBinPath*") {
    $newPath = $currentPath + ";$mavenBinPath"
    [Environment]::SetEnvironmentVariable("Path", $newPath, "Machine")
    Write-Host "Maven ajoute au PATH!" -ForegroundColor Green
} else {
    Write-Host "Maven est deja dans le PATH" -ForegroundColor Yellow
}

# Nettoyer le fichier temporaire
Remove-Item -Path $downloadPath -Force -ErrorAction SilentlyContinue

Write-Host ""
Write-Host "=== Maven installe avec succes ===" -ForegroundColor Green
Write-Host "Installation dans: $installPath" -ForegroundColor Cyan
Write-Host ""
Write-Host "IMPORTANT: Redemarrez PowerShell pour que les changements prennent effet!" -ForegroundColor Yellow
Write-Host "Puis verifiez avec: mvn --version" -ForegroundColor Cyan
Write-Host ""
pause
