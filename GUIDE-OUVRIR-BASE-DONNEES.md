# 📖 Guide : Ouvrir la Base de Données

## 🗄️ Emplacement
**Fichier :** `C:\Users\DELL\Desktop\javagame\baccalaureat.db`

---

## 🛠️ Méthodes pour Ouvrir la Base de Données

### Méthode 1 : DB Browser for SQLite (Recommandé - Graphique)

1. **Télécharger DB Browser for SQLite**
   - Site web : https://sqlitebrowser.org/
   - Téléchargez la version Windows
   - Installez l'application

2. **Ouvrir la base de données**
   - Lancez DB Browser for SQLite
   - Cliquez sur "Ouvrir une base de données"
   - Naviguez vers `C:\Users\DELL\Desktop\javagame\baccalaureat.db`
   - Cliquez sur "Ouvrir"

3. **Explorer les données**
   - Onglet "Structure de la base de données" : Voir les tables
   - Onglet "Données" : Voir et modifier les données
   - Onglet "SQL" : Exécuter des requêtes SQL

**Avantages :**
- Interface graphique intuitive
- Visualisation facile des données
- Exécution de requêtes SQL
- Export des données

---

### Méthode 2 : Ligne de Commande (sqlite3)

1. **Installer sqlite3**
   ```powershell
   # Avec Chocolatey
   choco install sqlite -y
   
   # Ou téléchargez depuis https://www.sqlite.org/download.html
   ```

2. **Ouvrir la base de données**
   ```powershell
   cd C:\Users\DELL\Desktop\javagame
   sqlite3 baccalaureat.db
   ```

3. **Commandes utiles**
   ```sql
   .tables                    -- Lister les tables
   .schema categories         -- Voir la structure d'une table
   SELECT * FROM categories;  -- Voir les données
   .quit                     -- Quitter
   ```

---

### Méthode 3 : Outil Java Intégré

1. **Exécuter le visualiseur**
   ```powershell
   cd C:\Users\DELL\Desktop\javagame
   mvn exec:java -Dexec.mainClass="com.baccalaureat.util.ViewDatabase"
   ```

2. **Ou utiliser le script**
   ```powershell
   .\view-database.ps1
   ```

**Affiche :**
- Liste des tables
- Catégories
- Mots validés (cache)
- Sessions de jeu
- Statistiques

---

### Méthode 4 : Script Batch

Double-cliquez sur :
```
ouvrir-base-donnees.bat
```

Ce script :
- Vérifie l'existence de la base de données
- Ouvre l'explorateur Windows sur le fichier
- Donne des instructions pour l'ouvrir

---

## 📊 Requêtes SQL Utiles

### Voir toutes les catégories
```sql
SELECT * FROM categories ORDER BY order_index;
```

### Voir les mots validés
```sql
SELECT 
    vw.word, 
    vw.letter, 
    c.name as category,
    vw.validated_at
FROM validated_words vw
JOIN categories c ON vw.category_id = c.id
ORDER BY vw.validated_at DESC;
```

### Voir les sessions de jeu
```sql
SELECT 
    id,
    player_name,
    letter,
    start_time,
    end_time,
    is_multiplayer
FROM game_sessions
ORDER BY start_time DESC;
```

### Statistiques
```sql
-- Nombre total de mots en cache
SELECT COUNT(*) FROM validated_words;

-- Mots les plus utilisés
SELECT word, COUNT(*) as count
FROM validated_words
GROUP BY word
ORDER BY count DESC
LIMIT 10;

-- Catégories les plus utilisées
SELECT 
    c.name,
    COUNT(vw.id) as total_words
FROM categories c
LEFT JOIN validated_words vw ON c.id = vw.category_id
GROUP BY c.id
ORDER BY total_words DESC;
```

---

## 🔧 Maintenance

### Sauvegarder la base de données
```powershell
# Copier le fichier
Copy-Item baccalaureat.db baccalaureat.db.backup
```

### Réinitialiser la base de données
```powershell
# Supprimer et recréer
Remove-Item baccalaureat.db
# Relancer l'application (les tables seront recréées)
```

### Vérifier l'intégrité
Dans DB Browser for SQLite :
- Menu : Outils → Vérifier l'intégrité

---

## 💡 Astuces

1. **DB Browser for SQLite** est la méthode la plus simple et visuelle
2. Utilisez l'onglet **SQL** pour exécuter des requêtes personnalisées
3. Exportez les données en CSV depuis DB Browser si nécessaire
4. La base de données est locale, pas besoin de serveur

---

## ❓ Problèmes Courants

### "Fichier verrouillé"
- Fermez l'application Java si elle est ouverte
- Fermez DB Browser si ouvert
- Réessayez

### "Base de données corrompue"
- Supprimez `baccalaureat.db`
- Relancez l'application (les tables seront recréées)

### "Fichier introuvable"
- Vérifiez que vous êtes dans le bon répertoire
- La base est créée au premier lancement de l'application
