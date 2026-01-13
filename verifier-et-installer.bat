@echo off
echo ========================================
echo Verification de Java et Maven
echo ========================================
echo.

REM Verifier Java
where java >nul 2>&1
if %errorLevel% equ 0 (
    echo [OK] Java est installe
    java -version 2>&1 | findstr /i "version"
) else (
    echo [ERREUR] Java n'est pas installe
)

echo.

REM Verifier Maven
where mvn >nul 2>&1
if %errorLevel% equ 0 (
    echo [OK] Maven est installe
    mvn --version 2>&1 | findstr /i "Apache Maven"
) else (
    echo [ERREUR] Maven n'est pas installe
)

echo.
echo ========================================
echo.

REM Si les deux sont installes, proposer de lancer le projet
where java >nul 2>&1
set JAVA_OK=%errorLevel%
where mvn >nul 2>&1
set MAVEN_OK=%errorLevel%

if %JAVA_OK% equ 0 if %MAVEN_OK% equ 0 (
    echo Les deux sont installes! Voulez-vous lancer le projet? (O/N)
    set /p REPONSE=
    if /i "%REPONSE%"=="O" (
        echo.
        echo Compilation et execution du projet...
        cd /d "%~dp0"
        mvn clean javafx:run
        pause
        exit /b 0
    )
) else (
    echo Pour installer Java et Maven:
    echo 1. Clic droit sur install-all.bat
    echo 2. Executer en tant qu'administrateur
    echo.
)

pause
