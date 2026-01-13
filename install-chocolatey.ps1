# Script d'installation de Chocolatey (gestionnaire de paquets Windows)
# Execute en tant qu'administrateur

Write-Host "=== Installation de Chocolatey ===" -ForegroundColor Cyan
Write-Host ""

# Verifier si on est administrateur
$isAdmin = ([Security.Principal.WindowsPrincipal] [Security.Principal.WindowsIdentity]::GetCurrent()).IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)

if (-not $isAdmin) {
    Write-Host "ERREUR: Ce script doit etre execute en tant qu'administrateur" -ForegroundColor Red
    Write-Host "Clic droit sur PowerShell -> Executer en tant qu'administrateur" -ForegroundColor Yellow
    pause
    exit 1
}

Write-Host "Installation de Chocolatey..." -ForegroundColor Yellow
Set-ExecutionPolicy Bypass -Scope Process -Force
[System.Net.ServicePointManager]::SecurityProtocol = [System.Net.ServicePointManager]::SecurityProtocol -bor 3072
iex ((New-Object System.Net.WebClient).DownloadString('https://community.chocolatey.org/install.ps1'))

Write-Host ""
Write-Host "=== Chocolatey installe avec succes ===" -ForegroundColor Green
Write-Host ""
Write-Host "Maintenant, installez Java et Maven:" -ForegroundColor Cyan
Write-Host "  choco install openjdk17 maven -y" -ForegroundColor Green
Write-Host ""
Write-Host "Ou executez: .\install-dependencies.ps1" -ForegroundColor Green
