# 📚 Documentation Complète - Baccalauréat+

## 🎮 Vue d'ensemble du Projet

**Baccalauréat+** (لعبة الحروف) est une application desktop Java développée avec JavaFX qui implémente le jeu du Baccalauréat avec des fonctionnalités avancées de validation, multijoueur et persistance de données.

---

## 🏗️ Architecture du Projet

### Structure MVC (Model-View-Controller)

```
javagame/
├── src/main/java/com/baccalaureat/
│   ├── Main.java                          # Point d'entrée de l'application
│   ├── controller/                        # Contrôleurs (Vue)
│   │   ├── MainController.java            # Menu principal
│   │   ├── GameController.java            # Mode solo
│   │   ├── LocalGameController.java       # Mode multijoueur local
│   │   ├── LocalMultiplayerSetupController.java
│   │   ├── CategoriesController.java      # Gestion des catégories
│   │   └── SettingsController.java        # Paramètres
│   ├── model/                             # Modèles de données
│   │   ├── Category.java                  # Entité Catégorie
│   │   ├── Word.java                      # Entité Mot
│   │   ├── GameSession.java               # Session de jeu
│   │   └── DatabaseManager.java           # Gestionnaire de base de données
│   ├── dao/                               # Data Access Object
│   │   ├── CategoryDAO.java               # Accès aux catégories
│   │   └── WordDAO.java                   # Accès aux mots validés
│   ├── service/                           # Services métier
│   │   ├── WordValidationService.java     # Validation des mots
│   │   └── MultiplayerService.java        # Multijoueur réseau
│   └── util/                              # Utilitaires
│       └── ConfigManager.java             # Gestion de configuration
│
├── src/main/resources/com/baccalaureat/view/
│   ├── main.fxml                          # Vue menu principal
│   ├── game.fxml                          # Vue jeu solo
│   ├── local-game.fxml                    # Vue jeu multijoueur
│   ├── local-multiplayer-setup.fxml      # Configuration multijoueur
│   ├── categories.fxml                    # Gestion catégories
│   ├── settings.fxml                      # Paramètres
│   └── styles.css                         # Styles CSS
│
├── pom.xml                                # Configuration Maven
├── baccalaureat.db                        # Base de données SQLite
└── config.properties                      # Configuration application
```

---

## 🗄️ Base de Données SQLite

### Emplacement
**Chemin :** `C:\Users\DELL\Desktop\javagame\baccalaureat.db`

La base de données est créée automatiquement au premier lancement de l'application dans le répertoire du projet.

### Structure de la Base de Données

#### 1. Table `categories`
Stocke les catégories de jeu personnalisables.

```sql
CREATE TABLE categories (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL UNIQUE,
    order_index INTEGER NOT NULL DEFAULT 0
);
```

**Colonnes :**
- `id` : Identifiant unique (clé primaire)
- `name` : Nom de la catégorie (unique)
- `order_index` : Ordre d'affichage

**Catégories par défaut :**
- Pays, Ville, Animal, Plante, Prénom
- Objet, Couleur, Métier, Sport, Aliment

#### 2. Table `validated_words`
Cache des mots validés pour éviter les appels API répétés.

```sql
CREATE TABLE validated_words (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    word TEXT NOT NULL,
    letter TEXT NOT NULL,
    category_id INTEGER,
    validated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id),
    UNIQUE(word, letter, category_id)
);
```

**Colonnes :**
- `id` : Identifiant unique
- `word` : Le mot validé
- `letter` : La lettre avec laquelle le mot commence
- `category_id` : Référence à la catégorie
- `validated_at` : Date de validation

**Fonction :** Cette table sert de cache local. Si un mot a déjà été validé, il est accepté immédiatement sans appel API.

#### 3. Table `game_sessions`
Historique des sessions de jeu.

```sql
CREATE TABLE game_sessions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    session_id TEXT,
    letter TEXT NOT NULL,
    player_name TEXT NOT NULL,
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    is_multiplayer INTEGER DEFAULT 0
);
```

**Colonnes :**
- `id` : Identifiant unique
- `session_id` : ID de session (pour multijoueur)
- `letter` : Lettre utilisée dans la partie
- `player_name` : Nom du joueur
- `start_time` : Heure de début
- `end_time` : Heure de fin
- `is_multiplayer` : 1 si multijoueur, 0 sinon

#### 4. Table `answers`
Réponses données par les joueurs.

```sql
CREATE TABLE answers (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    session_id INTEGER,
    category_id INTEGER,
    word TEXT NOT NULL,
    is_valid INTEGER DEFAULT 1,
    FOREIGN KEY (session_id) REFERENCES game_sessions(id),
    FOREIGN KEY (category_id) REFERENCES categories(id)
);
```

**Colonnes :**
- `id` : Identifiant unique
- `session_id` : Référence à la session
- `category_id` : Référence à la catégorie
- `word` : Mot proposé
- `is_valid` : 1 si valide, 0 sinon

### Gestion de la Base de Données

#### DatabaseManager.java
Classe singleton qui gère la connexion et l'initialisation de la base de données.

**Méthodes principales :**
- `getInstance()` : Récupère l'instance unique
- `initializeDatabase()` : Crée les tables si elles n'existent pas
- `getConnection()` : Obtient une connexion à la base
- `getAllCategories()` : Récupère toutes les catégories

**Initialisation automatique :**
- Les tables sont créées au premier lancement
- Les catégories par défaut sont insérées si la table est vide

### Accès aux Données (DAO)

#### CategoryDAO.java
Gère les opérations CRUD sur les catégories :
- `findAll()` : Récupère toutes les catégories
- `findById(int id)` : Trouve une catégorie par ID
- `insert(Category category)` : Ajoute une catégorie
- `update(Category category)` : Met à jour une catégorie
- `delete(int id)` : Supprime une catégorie

#### WordDAO.java
Gère le cache des mots validés :
- `isWordValidated(String word, String letter, int categoryId)` : Vérifie si un mot est déjà validé
- `insertValidatedWord(String word, String letter, int categoryId)` : Ajoute un mot au cache

---

## 🔧 Technologies Utilisées

### Backend
- **Java 17** : Langage de programmation
- **JavaFX 21** : Framework d'interface graphique
- **SQLite** : Base de données embarquée (via sqlite-jdbc 3.44.1.0)
- **Maven** : Gestion des dépendances et build

### Bibliothèques
- **OkHttp 4.12.0** : Client HTTP pour les appels API
- **Gson 2.10.1** : Parsing JSON
- **SLF4J 2.0.9** : Logging

---

## 🎯 Fonctionnalités

### 1. Mode Solo
- Sélection aléatoire d'une lettre
- Saisie de mots pour chaque catégorie
- Validation automatique des mots
- Timer configurable
- Affichage des résultats avec score

### 2. Mode Multijoueur Local
- Deux fenêtres séparées (une par joueur)
- Même lettre et mêmes catégories
- Timer synchronisé
- Comparaison automatique des scores
- Affichage du gagnant

### 3. Gestion des Catégories
- Ajout de nouvelles catégories
- Modification des catégories existantes
- Suppression de catégories
- Persistance dans la base de données

### 4. Validation des Mots
**Processus en 3 étapes :**

1. **Vérification locale** : Si le mot est dans `validated_words` → Accepté immédiatement
2. **Validation API** : Si pas en cache → Appel à l'API web (Free Dictionary API)
3. **Mise en cache** : Si validé → Insertion dans `validated_words` pour validation future

**Mode permissif :** Si l'API échoue mais que le format est valide (lettres uniquement, longueur ≥ 2), le mot est accepté (pour les noms propres, mots français, etc.)

### 5. Configuration
- URL de l'API de validation (configurable)
- Port multijoueur réseau
- Durée du timer
- Fichier `config.properties` créé automatiquement

---

## 🎨 Design et Interface

### Styles CSS
Fichier `styles.css` avec :
- Dégradés de couleurs (violet/bleu)
- Effets d'ombre et bordures arrondies
- Animations au survol des boutons
- Styles pour tous les composants

### Éléments Visuels
- Emojis dans les titres et boutons
- Couleurs distinctes par type de bouton
- Indicateurs visuels pour réponses valides/invalides
- Barre de progression animée

---

## 📦 Installation et Exécution

### Prérequis
- Java JDK 17+
- Maven 3.6+

### Installation
```bash
# Vérifier l'installation
.\check-installation.ps1

# Installer Java et Maven (si nécessaire)
.\install-all.bat  # En tant qu'administrateur
```

### Exécution
```bash
# Méthode 1 : Script batch
.\LANCEZ-MOI.bat

# Méthode 2 : Maven
mvn clean javafx:run

# Méthode 3 : Script PowerShell
.\run.bat
```

---

## 🔍 Accès à la Base de Données

### Outils Recommandés

#### DB Browser for SQLite
1. Téléchargez : https://sqlitebrowser.org/
2. Ouvrez le fichier `baccalaureat.db`
3. Explorez les tables et données

#### Ligne de commande
```bash
# Si sqlite3 est installé
sqlite3 baccalaureat.db

# Commandes utiles
.tables                    # Lister les tables
SELECT * FROM categories;  # Voir les catégories
SELECT * FROM validated_words;  # Voir le cache
```

### Requêtes Utiles

```sql
-- Voir toutes les catégories
SELECT * FROM categories ORDER BY order_index;

-- Voir les mots validés pour une lettre
SELECT * FROM validated_words WHERE letter = 'A';

-- Voir l'historique des sessions
SELECT * FROM game_sessions ORDER BY start_time DESC;

-- Statistiques : mots les plus utilisés
SELECT word, COUNT(*) as count 
FROM validated_words 
GROUP BY word 
ORDER BY count DESC 
LIMIT 10;
```

---

## 📝 Fichiers de Configuration

### config.properties
Créé automatiquement au premier lancement :
```properties
api.url=https://api.dictionaryapi.dev/api/v2/entries/en/{word}
api.enabled=true
multiplayer.port=8888
game.timer.seconds=300
```

### baccalaureat.db
Base de données SQLite créée automatiquement.

---

## 🐛 Dépannage

### Base de données
- **Fichier corrompu** : Supprimez `baccalaureat.db` et relancez (les tables seront recréées)
- **Permissions** : Vérifiez que l'application peut écrire dans le répertoire
- **Emplacement** : La base est créée dans le répertoire de travail de l'application

### Validation API
- Vérifiez votre connexion Internet
- Vérifiez l'URL de l'API dans les paramètres
- Les mots français/noms propres sont acceptés même si l'API (anglaise) ne les trouve pas

---

## 📊 Statistiques et Données

La base de données permet de :
- Conserver l'historique des parties
- Analyser les performances des joueurs
- Optimiser la validation (cache local)
- Personnaliser les catégories

---

## 🚀 Améliorations Futures Possibles

- Export des résultats en PDF/CSV
- Statistiques détaillées (mots les plus utilisés, catégories difficiles)
- Mode classement avec score cumulé
- Thèmes graphiques (sombre/clair)
- Internationalisation (I18N)
- Support de plusieurs langues pour la validation

---

## 👨‍💻 Auteur

Projet développé dans le cadre du **Module Java Avancé**  
**Pr. Mohammed Reda CHBIHI**

---

## 📄 Licence

Ce projet est un projet éducatif.
