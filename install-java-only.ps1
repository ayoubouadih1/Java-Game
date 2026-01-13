# Script d'installation de Java JDK 17 seul
# Execute en tant qu'administrateur

Write-Host "=== Installation de Java JDK 17 ===" -ForegroundColor Cyan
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
    Write-Host "Chocolatey detecte! Installation de Java via Chocolatey..." -ForegroundColor Green
    Write-Host ""
    choco install openjdk17 -y
    Write-Host ""
    Write-Host "=== Java installe avec succes ===" -ForegroundColor Green
    Write-Host "Redemarrez PowerShell et verifiez avec: java -version" -ForegroundColor Cyan
    pause
    exit 0
}

Write-Host "Chocolatey n'est pas installe." -ForegroundColor Yellow
Write-Host ""
Write-Host "Pour installer Java manuellement:" -ForegroundColor Cyan
Write-Host "1. Telechargez Java JDK 17 depuis: https://adoptium.net/temurin/releases/?version=17" -ForegroundColor White
Write-Host "2. Choisissez 'Windows x64 Installer (.msi)'" -ForegroundColor White
Write-Host "3. Installez en suivant l'assistant" -ForegroundColor White
Write-Host "4. Java sera ajoute au PATH automatiquement" -ForegroundColor White
Write-Host ""
Write-Host "Ou installez Chocolatey d'abord:" -ForegroundColor Yellow
Write-Host "  .\install-chocolatey.ps1" -ForegroundColor Green
Write-Host ""
pause
