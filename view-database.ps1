# Script PowerShell pour visualiser la base de donnees SQLite
# Requiert sqlite3 ou utilise une alternative

$dbPath = "baccalaureat.db"

if (-not (Test-Path $dbPath)) {
    Write-Host "ERREUR: Base de donnees introuvable: $dbPath" -ForegroundColor Red
    exit 1
}

Write-Host "=== Base de donnees: $dbPath ===" -ForegroundColor Cyan
Write-Host ""

# Verifier si sqlite3 est disponible
$sqlite3 = Get-Command sqlite3 -ErrorAction SilentlyContinue

if ($sqlite3) {
    Write-Host "Utilisation de sqlite3..." -ForegroundColor Green
    Write-Host ""
    
    # Afficher les tables
    Write-Host "TABLES DISPONIBLES:" -ForegroundColor Yellow
    sqlite3 $dbPath ".tables"
    Write-Host ""
    
    # Afficher les categories
    Write-Host "CATEGORIES:" -ForegroundColor Yellow
    sqlite3 $dbPath "SELECT * FROM categories ORDER BY order_index;"
    Write-Host ""
    
    # Afficher le nombre de mots valides
    Write-Host "MOTS VALIDES (Cache):" -ForegroundColor Yellow
    sqlite3 $dbPath "SELECT COUNT(*) as total FROM validated_words;"
    Write-Host ""
    sqlite3 $dbPath "SELECT word, letter, (SELECT name FROM categories WHERE id = category_id) as category FROM validated_words ORDER BY validated_at DESC LIMIT 20;"
    Write-Host ""
    
    # Afficher les sessions
    Write-Host "SESSIONS DE JEU:" -ForegroundColor Yellow
    sqlite3 $dbPath "SELECT id, player_name, letter, start_time, end_time FROM game_sessions ORDER BY start_time DESC LIMIT 10;"
    
} else {
    Write-Host "sqlite3 n'est pas installe." -ForegroundColor Yellow
    Write-Host ""
    Write-Host "Options:" -ForegroundColor Cyan
    Write-Host "1. Installer sqlite3:" -ForegroundColor White
    Write-Host "   choco install sqlite -y" -ForegroundColor Green
    Write-Host ""
    Write-Host "2. Utiliser DB Browser for SQLite (graphique):" -ForegroundColor White
    Write-Host "   Telechargez depuis: https://sqlitebrowser.org/" -ForegroundColor Green
    Write-Host ""
    Write-Host "3. Ouvrir avec un outil Java:" -ForegroundColor White
    Write-Host "   mvn exec:java -Dexec.mainClass=ViewDatabase" -ForegroundColor Green
}
