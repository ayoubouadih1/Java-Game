# 🗄️ Schéma de la Base de Données - Baccalauréat+

## Diagramme Entité-Relation

```
┌─────────────────┐
│   categories    │
├─────────────────┤
│ id (PK)         │
│ name (UNIQUE)   │
│ order_index     │
└────────┬────────┘
         │
         │ 1:N
         │
┌────────▼──────────────────┐
│     validated_words       │
├───────────────────────────┤
│ id (PK)                   │
│ word                      │
│ letter                    │
│ category_id (FK)          │
│ validated_at              │
│ UNIQUE(word,letter,category_id)│
└───────────────────────────┘

┌─────────────────┐
│  game_sessions  │
├─────────────────┤
│ id (PK)         │
│ session_id      │
│ letter          │
│ player_name     │
│ start_time      │
│ end_time        │
│ is_multiplayer  │
└────────┬────────┘
         │
         │ 1:N
         │
┌────────▼────────┐
│    answers     │
├────────────────┤
│ id (PK)        │
│ session_id (FK)│
│ category_id (FK)│
│ word           │
│ is_valid       │
└────────────────┘
         │
         │ N:1
         │
┌────────┴────────┐
│   categories    │
└─────────────────┘
```

## Description Détaillée des Tables

### Table: `categories`

| Colonne      | Type    | Contraintes              | Description                    |
|--------------|---------|--------------------------|--------------------------------|
| id           | INTEGER | PRIMARY KEY, AUTOINCREMENT| Identifiant unique            |
| name         | TEXT    | NOT NULL, UNIQUE         | Nom de la catégorie            |
| order_index  | INTEGER | NOT NULL, DEFAULT 0      | Ordre d'affichage              |

**Index :**
- Index unique sur `name`

**Données par défaut :**
- Pays, Ville, Animal, Plante, Prénom
- Objet, Couleur, Métier, Sport, Aliment

---

### Table: `validated_words`

| Colonne      | Type      | Contraintes                          | Description                    |
|--------------|-----------|--------------------------------------|--------------------------------|
| id           | INTEGER   | PRIMARY KEY, AUTOINCREMENT           | Identifiant unique            |
| word         | TEXT      | NOT NULL                              | Le mot validé                 |
| letter       | TEXT      | NOT NULL                              | Lettre de début               |
| category_id  | INTEGER   | FOREIGN KEY → categories(id)         | Catégorie associée            |
| validated_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP             | Date de validation            |

**Index :**
- Index unique sur `(word, letter, category_id)`

**Fonction :** Cache local pour éviter les appels API répétés.

**Exemple de données :**
```
id | word    | letter | category_id | validated_at
1  | france  | F      | 1           | 2026-01-06 15:30:00
2  | paris   | P      | 2           | 2026-01-06 15:31:00
```

---

### Table: `game_sessions`

| Colonne       | Type      | Contraintes              | Description                    |
|---------------|-----------|--------------------------|--------------------------------|
| id            | INTEGER   | PRIMARY KEY, AUTOINCREMENT| Identifiant unique            |
| session_id    | TEXT      |                          | ID de session (multijoueur)   |
| letter        | TEXT      | NOT NULL                 | Lettre utilisée               |
| player_name   | TEXT      | NOT NULL                 | Nom du joueur                  |
| start_time    | TIMESTAMP |                          | Heure de début                 |
| end_time      | TIMESTAMP |                          | Heure de fin                   |
| is_multiplayer| INTEGER   | DEFAULT 0                | 1=multijoueur, 0=solo          |

**Exemple de données :**
```
id | session_id | letter | player_name | start_time          | end_time            | is_multiplayer
1  | NULL       | A      | Alice       | 2026-01-06 15:00:00 | 2026-01-06 15:05:00 | 0
2  | abc123     | B      | Bob         | 2026-01-06 15:10:00 | 2026-01-06 15:15:00 | 1
```

---

### Table: `answers`

| Colonne      | Type    | Contraintes                          | Description                    |
|--------------|---------|--------------------------------------|--------------------------------|
| id           | INTEGER | PRIMARY KEY, AUTOINCREMENT           | Identifiant unique            |
| session_id   | INTEGER | FOREIGN KEY → game_sessions(id)      | Session associée              |
| category_id  | INTEGER | FOREIGN KEY → categories(id)          | Catégorie associée            |
| word         | TEXT    | NOT NULL                              | Mot proposé                   |
| is_valid     | INTEGER | DEFAULT 1                             | 1=valide, 0=invalide          |

**Exemple de données :**
```
id | session_id | category_id | word    | is_valid
1  | 1          | 1           | france  | 1
2  | 1          | 2           | paris   | 1
3  | 1          | 3           | abcd    | 0
```

---

## Relations

### 1. categories → validated_words
- **Type :** 1:N (Une catégorie peut avoir plusieurs mots validés)
- **Clé étrangère :** `validated_words.category_id` → `categories.id`
- **Action :** CASCADE (si une catégorie est supprimée, ses mots validés peuvent être supprimés)

### 2. categories → answers
- **Type :** 1:N (Une catégorie peut avoir plusieurs réponses)
- **Clé étrangère :** `answers.category_id` → `categories.id`

### 3. game_sessions → answers
- **Type :** 1:N (Une session peut avoir plusieurs réponses)
- **Clé étrangère :** `answers.session_id` → `game_sessions.id`

---

## Requêtes SQL Utiles

### Voir toutes les catégories
```sql
SELECT * FROM categories ORDER BY order_index;
```

### Voir les mots validés pour une lettre
```sql
SELECT vw.word, c.name as category
FROM validated_words vw
JOIN categories c ON vw.category_id = c.id
WHERE vw.letter = 'A'
ORDER BY c.order_index;
```

### Statistiques : mots les plus utilisés
```sql
SELECT word, COUNT(*) as usage_count
FROM validated_words
GROUP BY word
ORDER BY usage_count DESC
LIMIT 10;
```

### Historique des parties
```sql
SELECT 
    gs.id,
    gs.player_name,
    gs.letter,
    gs.start_time,
    gs.end_time,
    COUNT(a.id) as total_answers,
    SUM(a.is_valid) as valid_answers
FROM game_sessions gs
LEFT JOIN answers a ON gs.id = a.session_id
GROUP BY gs.id
ORDER BY gs.start_time DESC;
```

### Performance par catégorie
```sql
SELECT 
    c.name as category,
    COUNT(DISTINCT vw.word) as unique_words,
    COUNT(vw.id) as total_validations
FROM categories c
LEFT JOIN validated_words vw ON c.id = vw.category_id
GROUP BY c.id
ORDER BY total_validations DESC;
```

---

## Maintenance

### Sauvegarde
```bash
# Copier la base de données
cp baccalaureat.db baccalaureat.db.backup
```

### Réinitialisation
```bash
# Supprimer et recréer
rm baccalaureat.db
# Relancer l'application (les tables seront recréées)
```

### Vérification de l'intégrité
```sql
-- Vérifier les clés étrangères
PRAGMA foreign_key_check;

-- Vérifier l'intégrité de la base
PRAGMA integrity_check;
```

---

## Optimisations

### Index Recommandés
```sql
-- Index sur validated_words pour recherche rapide
CREATE INDEX idx_validated_words_lookup 
ON validated_words(letter, category_id, word);

-- Index sur game_sessions pour recherche par date
CREATE INDEX idx_game_sessions_date 
ON game_sessions(start_time DESC);
```

### Nettoyage
```sql
-- Supprimer les anciennes sessions (plus de 30 jours)
DELETE FROM game_sessions 
WHERE start_time < datetime('now', '-30 days');

-- Supprimer les réponses orphelines
DELETE FROM answers 
WHERE session_id NOT IN (SELECT id FROM game_sessions);
```
