@echo off
echo ========================================
echo  Push vers GitHub - Baccalauréat+
echo ========================================
echo.

cd /d "%~dp0"

echo [1/6] Verification de Git...
git --version >nul 2>&1
if errorlevel 1 (
    echo ERREUR: Git n'est pas installe!
    echo Telechargez Git depuis https://git-scm.com/download/win
    pause
    exit /b 1
)
echo OK - Git est installe
echo.

echo [2/6] Initialisation du depot Git (si necessaire)...
if not exist .git (
    git init
    echo Depot Git initialise
) else (
    echo Depot Git deja initialise
)
echo.

echo [3/6] Configuration du remote GitHub...
git remote remove origin 2>nul
git remote add origin https://github.com/ayoubouadih1/Java-Game.git
echo Remote configure: https://github.com/ayoubouadih1/Java-Game.git
echo.

echo [4/6] Ajout des fichiers...
git add .
echo Fichiers ajoutes
echo.

echo [5/6] Creation du commit...
git commit -m "Initial commit: Application Baccalauréat+ avec JavaFX, SQLite, Firebase et Azure API

- Architecture MVC complete
- Mode solo et multijoueur (local et Firebase)
- Validation des mots via API (Dictionnaire et Azure)
- Base de donnees SQLite
- Interface JavaFX moderne
- Documentation LaTeX complete"
if errorlevel 1 (
    echo ATTENTION: Aucun changement a committer ou erreur
) else (
    echo Commit cree avec succes
)
echo.

echo [6/6] Push vers GitHub...
git branch -M main
git push -u origin main
if errorlevel 1 (
    echo.
    echo ERREUR lors du push!
    echo.
    echo Solutions possibles:
    echo 1. Verifiez votre connexion Internet
    echo 2. Verifiez vos identifiants GitHub
    echo 3. Utilisez un Personal Access Token au lieu du mot de passe
    echo    (GitHub Settings ^> Developer settings ^> Personal access tokens)
    echo.
) else (
    echo.
    echo ========================================
    echo  SUCCES! Code pousse vers GitHub
    echo ========================================
    echo.
    echo Depot: https://github.com/ayoubouadih1/Java-Game
    echo.
)

pause
