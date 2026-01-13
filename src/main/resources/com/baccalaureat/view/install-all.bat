@echo off
echo ========================================
echo Installation de Java et Maven
echo ========================================
echo.

REM Verifier si on est administrateur
net session >nul 2>&1
if %errorLevel% neq 0 (
    echo ERREUR: Ce script doit etre execute en tant qu'administrateur
    echo Clic droit sur ce fichier -^> Executer en tant qu'administrateur
    pause
    exit /b 1
)

echo Verification de Chocolatey...
where choco >nul 2>&1
if %errorLevel% equ 0 (
    echo Chocolatey detecte!
    echo.
    echo Installation de OpenJDK 17...
    choco install openjdk17 -y
    echo.
    echo Installation de Maven...
    choco install maven -y
    echo.
    echo ========================================
    echo Installation terminee!
    echo ========================================
    echo.
    echo Redemarrez PowerShell et executez: mvn clean javafx:run
    pause
    exit /b 0
)

echo Chocolatey n'est pas installe.
echo.
echo Installation de Chocolatey...
echo.

powershell -NoProfile -ExecutionPolicy Bypass -Command "Set-ExecutionPolicy Bypass -Scope Process -Force; [System.Net.ServicePointManager]::SecurityProtocol = [System.Net.ServicePointManager]::SecurityProtocol -bor 3072; iex ((New-Object System.Net.WebClient).DownloadString('https://community.chocolatey.org/install.ps1'))"

if %errorLevel% neq 0 (
    echo.
    echo ERREUR lors de l'installation de Chocolatey
    echo.
    echo Installation manuelle requise:
    echo 1. Telechargez Java JDK 17 depuis: https://adoptium.net/
    echo 2. Telechargez Maven depuis: https://maven.apache.org/download.cgi
    pause
    exit /b 1
)

echo.
echo Chocolatey installe avec succes!
echo.
echo Installation de OpenJDK 17...
choco install openjdk17 -y
echo.
echo Installation de Maven...
choco install maven -y
echo.
echo ========================================
echo Installation terminee!
echo ========================================
echo.
echo Redemarrez PowerShell et executez: mvn clean javafx:run
pause
