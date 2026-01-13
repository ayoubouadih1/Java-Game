# Script d'installation automatique de Java et Maven
# Execute en tant qu'administrateur

Write-Host "=== Installation de Java et Maven ===" -ForegroundColor Cyan
Write-Host ""

# Verifier si on est administrateur
$isAdmin = ([Security.Principal.WindowsPrincipal] [Security.Principal.WindowsIdentity]::GetCurrent()).IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)

if (-not $isAdmin) {
    Write-Host "ATTENTION: Ce script doit etre execute en tant qu'administrateur" -ForegroundColor Yellow
    Write-Host "Clic droit sur PowerShell -> Executer en tant qu'administrateur" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "Ou utilisez Chocolatey si installe:" -ForegroundColor Yellow
    Write-Host "  choco install openjdk17 maven -y" -ForegroundColor Green
    exit 1
}

# Verifier si Chocolatey est installe
$chocoInstalled = Get-Command choco -ErrorAction SilentlyContinue

if ($chocoInstalled) {
    Write-Host "Chocolatey detecte! Installation via Chocolatey..." -ForegroundColor Green
    Write-Host ""
    
    Write-Host "Installation de OpenJDK 17..." -ForegroundColor Yellow
    choco install openjdk17 -y
    
    Write-Host ""
    Write-Host "Installation de Maven..." -ForegroundColor Yellow
    choco install maven -y
    
    Write-Host ""
    Write-Host "=== Installation terminee ===" -ForegroundColor Green
    Write-Host "Redemarrez PowerShell et executez: mvn clean javafx:run" -ForegroundColor Cyan
    
} else {
    Write-Host "Chocolatey n'est pas installe." -ForegroundColor Yellow
    Write-Host ""
    Write-Host "Option 1: Installer Chocolatey (recommandé)" -ForegroundColor Cyan
    Write-Host "  Executez dans PowerShell (admin):" -ForegroundColor White
    Write-Host "  Set-ExecutionPolicy Bypass -Scope Process -Force; [System.Net.ServicePointManager]::SecurityProtocol = [System.Net.ServicePointManager]::SecurityProtocol -bor 3072; iex ((New-Object System.Net.WebClient).DownloadString('https://community.chocolatey.org/install.ps1'))" -ForegroundColor Green
    Write-Host ""
    Write-Host "Puis relancez ce script." -ForegroundColor Yellow
    Write-Host ""
    Write-Host "Option 2: Installation manuelle" -ForegroundColor Cyan
    Write-Host "  1. Telechargez Java JDK 17 depuis: https://adoptium.net/temurin/releases/?version=17" -ForegroundColor White
    Write-Host "  2. Telechargez Maven depuis: https://maven.apache.org/download.cgi" -ForegroundColor White
    Write-Host "  3. Installez Java et ajoutez-le au PATH" -ForegroundColor White
    Write-Host "  4. Extrayez Maven et ajoutez-le au PATH" -ForegroundColor White
}
