@echo off
title Visualisation Base de Donnees - Baccalaureat+
color 0B
echo.
echo ========================================
echo   Visualisation de la Base de Donnees
echo ========================================
echo.

cd /d "%~dp0"

if not exist "baccalaureat.db" (
    echo ERREUR: Base de donnees introuvable!
    echo Le fichier baccalaureat.db n'existe pas.
    echo.
    echo La base sera creee au premier lancement de l'application.
    pause
    exit /b 1
)

echo Base de donnees trouvee: baccalaureat.db
echo.
echo Options disponibles:
echo.
echo 1. Ouvrir avec DB Browser for SQLite (recommandé)
echo    - Telechargez depuis: https://sqlitebrowser.org/
echo    - Ouvrez le fichier baccalaureat.db
echo.
echo 2. Utiliser l'outil Java integre
echo    - Executez: .\view-database.ps1
echo.
echo 3. Installer sqlite3 en ligne de commande
echo    - Executez: choco install sqlite -y
echo.
echo.
echo Voulez-vous ouvrir avec l'explorateur Windows? (O/N)
set /p REPONSE=
if /i "%REPONSE%"=="O" (
    explorer.exe /select,"%CD%\baccalaureat.db"
    echo.
    echo Fichier selectionne dans l'explorateur.
    echo.
    echo Pour l'ouvrir avec DB Browser for SQLite:
    echo 1. Installez DB Browser depuis https://sqlitebrowser.org/
    echo 2. Clic droit sur baccalaureat.db
    echo 3. Ouvrir avec -^> DB Browser for SQLite
) else (
    echo.
    echo Pour visualiser la base de donnees:
    echo - Utilisez DB Browser for SQLite (graphique)
    echo - Ou installez sqlite3 et utilisez view-database.ps1
)

echo.
pause
