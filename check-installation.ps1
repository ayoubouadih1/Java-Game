# Script de verification de l'installation
Write-Host "=== Verification de l'installation ===" -ForegroundColor Cyan
Write-Host ""

# Verifier Java
Write-Host "Verification de Java..." -ForegroundColor Yellow
try {
    $javaVersion = java -version 2>&1 | Select-Object -First 1
    Write-Host "OK Java trouve: $javaVersion" -ForegroundColor Green
} catch {
    Write-Host "ERREUR Java n'est pas installe ou n'est pas dans le PATH" -ForegroundColor Red
    Write-Host "  Telechargez Java JDK 17+ depuis: https://adoptium.net/" -ForegroundColor Yellow
}

Write-Host ""

# Verifier Maven
Write-Host "Verification de Maven..." -ForegroundColor Yellow
try {
    $mvnVersion = mvn --version 2>&1 | Select-Object -First 1
    Write-Host "OK Maven trouve: $mvnVersion" -ForegroundColor Green
} catch {
    Write-Host "ERREUR Maven n'est pas installe ou n'est pas dans le PATH" -ForegroundColor Red
    Write-Host "  Telechargez Maven depuis: https://maven.apache.org/download.cgi" -ForegroundColor Yellow
}

Write-Host ""

# Verifier le fichier pom.xml
if (Test-Path "pom.xml") {
    Write-Host "OK Fichier pom.xml trouve" -ForegroundColor Green
} else {
    Write-Host "ERREUR Fichier pom.xml introuvable" -ForegroundColor Red
    Write-Host "  Assurez-vous d'etre dans le dossier du projet" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "=== Fin de la verification ===" -ForegroundColor Cyan
Write-Host ""
Write-Host "Si tout est installe, executez: mvn clean javafx:run" -ForegroundColor Green
