@echo off
REM Script pour lancer le projet Baccalaureat+
REM Ce script s'assure d'etre dans le bon repertoire

echo ========================================
echo Lancement du projet Baccalaureat+
echo ========================================
echo.

REM Aller dans le repertoire du script
cd /d "%~dp0"

REM Rafraichir le PATH pour inclure Maven
call refreshenv >nul 2>&1
if exist "C:\ProgramData\chocolatey\bin\mvn.cmd" (
    set "PATH=%PATH%;C:\ProgramData\chocolatey\bin"
)

REM Verifier que nous sommes dans le bon repertoire
if not exist "pom.xml" (
    echo ERREUR: Fichier pom.xml introuvable!
    echo Assurez-vous d'etre dans le repertoire du projet.
    pause
    exit /b 1
)

echo Repertoire: %CD%
echo.

REM Verifier Java
where java >nul 2>&1
if %errorLevel% neq 0 (
    echo ERREUR: Java n'est pas installe ou n'est pas dans le PATH
    pause
    exit /b 1
)

REM Verifier Maven
where mvn >nul 2>&1
if %errorLevel% neq 0 (
    echo ERREUR: Maven n'est pas installe ou n'est pas dans le PATH
    echo Essayez de redemarrer PowerShell apres l'installation.
    pause
    exit /b 1
)

echo [OK] Java et Maven detectes
echo.
echo Compilation et execution du projet...
echo.

REM Lancer Maven
mvn clean javafx:run

if %errorLevel% neq 0 (
    echo.
    echo ERREUR lors de l'execution
    pause
)
