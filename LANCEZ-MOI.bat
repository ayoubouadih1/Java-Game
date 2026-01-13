@echo off
title Baccalaureat+ - Lancement
color 0A
echo.
echo ========================================
echo    BACCALaUREAT+ - لعبة الحروف
echo ========================================
echo.

cd /d "%~dp0"

REM Chercher Java dans les emplacements communs
set "JAVA_HOME="
if exist "C:\Program Files\Eclipse Adoptium\jdk-17*" (
    for /d %%d in ("C:\Program Files\Eclipse Adoptium\jdk-17*") do set "JAVA_HOME=%%d"
) else if exist "C:\Program Files\Java\jdk-17*" (
    for /d %%d in ("C:\Program Files\Java\jdk-17*") do set "JAVA_HOME=%%d"
) else if exist "C:\Program Files\OpenJDK\openjdk-17*" (
    for /d %%d in ("C:\Program Files\OpenJDK\openjdk-17*") do set "JAVA_HOME=%%d"
) else (
    REM Essayer avec le PATH
    where java >nul 2>&1
    if %errorLevel% equ 0 (
        for /f "delims=" %%i in ('where java') do (
            set "JAVA_EXE=%%i"
            goto :extract_java_home
        )
        :extract_java_home
        set "JAVA_EXE=%JAVA_EXE:\bin\java.exe=%"
        set "JAVA_EXE=%JAVA_EXE:\bin\java=%"
        set "JAVA_HOME=%JAVA_EXE%"
    )
)

if "%JAVA_HOME%"=="" (
    echo ERREUR: Java JDK 17 non trouve!
    echo.
    echo Verifiez que Java est installe.
    echo.
    pause
    exit /b 1
)

REM Chercher Maven
set "MAVEN_PATH="
if exist "C:\ProgramData\chocolatey\lib\maven\apache-maven-3.9.12\bin\mvn.cmd" (
    set "MAVEN_PATH=C:\ProgramData\chocolatey\lib\maven\apache-maven-3.9.12\bin\mvn.cmd"
) else if exist "C:\Program Files\Apache\maven\bin\mvn.cmd" (
    set "MAVEN_PATH=C:\Program Files\Apache\maven\bin\mvn.cmd"
) else (
    where mvn >nul 2>&1
    if %errorLevel% equ 0 (
        set "MAVEN_PATH=mvn"
    )
)

if "%MAVEN_PATH%"=="" (
    echo ERREUR: Maven non trouve!
    echo.
    echo Verifiez que Maven est installe.
    echo.
    pause
    exit /b 1
)

if not exist "pom.xml" (
    echo ERREUR: Fichier pom.xml introuvable!
    pause
    exit /b 1
)

echo JAVA_HOME: %JAVA_HOME%
echo Maven: %MAVEN_PATH%
echo.
echo Compilation et execution du projet...
echo.

REM Definir JAVA_HOME et lancer Maven
set "JAVA_HOME=%JAVA_HOME%"
"%MAVEN_PATH%" clean javafx:run

if %errorLevel% neq 0 (
    echo.
    echo ERREUR lors de l'execution
    echo.
    echo Essayez de redemarrer votre terminal et relancer ce script.
    pause
)
