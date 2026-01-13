# Documentation du Projet - Baccalauréat+

## 📋 Résumé du Projet

Application desktop Java avec JavaFX implémentant le jeu "Baccalauréat" (لعبة الحروف) avec les fonctionnalités suivantes :

### ✅ Fonctionnalités Implémentées

1. **Mode Solo** ✓
   - Sélection aléatoire d'une lettre
   - Saisie de mots pour chaque catégorie
   - Validation automatique des mots
   - Timer configurable
   - Affichage des résultats

2. **Mode Multijoueur** ✓
   - Création de partie (hôte)
   - Rejoindre une partie distante
   - Communication via sockets TCP
   - Synchronisation de la lettre et des catégories

3. **Gestion des Catégories** ✓
   - Ajout de nouvelles catégories
   - Modification des catégories existantes
   - Suppression de catégories
   - Catégories par défaut au premier lancement

4. **Validation des Mots** ✓
   - Vérification dans la base de données locale (cache)
   - Validation via API web (Free Dictionary API par défaut)
   - Stockage des mots validés pour validation future
   - Vérification que le mot commence par la bonne lettre

5. **Interface JavaFX** ✓
   - Menu principal
   - Écran de jeu avec timer et barre de progression
   - Gestion des catégories
   - Paramètres de configuration
   - Interface multijoueur

6. **Base de Données** ✓
   - SQLite embarquée
   - Tables : categories, validated_words, game_sessions, answers
   - Initialisation automatique
   - Catégories par défaut

7. **Configuration** ✓
   - Fichier config.properties
   - Configuration de l'URL API
   - Configuration du port multijoueur
   - Configuration du timer

## 🏗️ Architecture

### Structure MVC

- **Modèle (Model)** : `Category`, `Word`, `GameSession`, `DatabaseManager`
- **Vue (View)** : Fichiers FXML dans `src/main/resources/com/baccalaureat/view/`
- **Contrôleur (Controller)** : `MainController`, `GameController`, `CategoriesController`, `SettingsController`, `MultiplayerController`

### Couches

1. **DAO (Data Access Object)** : `CategoryDAO`, `WordDAO`
2. **Services** : `WordValidationService`, `MultiplayerService`
3. **Utilitaires** : `ConfigManager`

## 📁 Structure des Fichiers

```
javagame/
├── src/
│   ├── main/
│   │   ├── java/com/baccalaureat/
│   │   │   ├── Main.java
│   │   │   ├── controller/
│   │   │   │   ├── MainController.java
│   │   │   │   ├── GameController.java
│   │   │   │   ├── CategoriesController.java
│   │   │   │   ├── SettingsController.java
│   │   │   │   └── MultiplayerController.java
│   │   │   ├── model/
│   │   │   │   ├── Category.java
│   │   │   │   ├── Word.java
│   │   │   │   ├── GameSession.java
│   │   │   │   └── DatabaseManager.java
│   │   │   ├── dao/
│   │   │   │   ├── CategoryDAO.java
│   │   │   │   └── WordDAO.java
│   │   │   ├── service/
│   │   │   │   ├── WordValidationService.java
│   │   │   │   └── MultiplayerService.java
│   │   │   └── util/
│   │   │       └── ConfigManager.java
│   │   └── resources/com/baccalaureat/view/
│   │       ├── main.fxml
│   │       ├── game.fxml
│   │       ├── categories.fxml
│   │       ├── settings.fxml
│   │       └── multiplayer.fxml
├── pom.xml
├── README.md
├── PROJET.md
├── .gitignore
├── run.bat
└── run.sh
```

## 🔧 Technologies Utilisées

- **Java 17** : Langage de programmation
- **JavaFX 21** : Framework d'interface graphique
- **SQLite** : Base de données embarquée (via sqlite-jdbc)
- **OkHttp 4.12.0** : Client HTTP pour les appels API
- **Gson 2.10.1** : Parsing JSON
- **Maven** : Gestion des dépendances et build
- **SLF4J** : Logging

## 🎯 Points Forts du Projet

1. **Architecture propre** : Séparation claire des responsabilités (MVC)
2. **Base de données** : Persistance locale avec SQLite
3. **Validation intelligente** : Cache local + API web
4. **Multijoueur** : Communication réseau via sockets TCP
5. **Interface moderne** : JavaFX avec FXML
6. **Configuration flexible** : Fichier properties pour personnalisation
7. **Gestion d'erreurs** : Try-catch appropriés et messages d'erreur clairs

## 🚀 Comment Exécuter

### Prérequis
- Java 17+
- Maven 3.6+

### Commandes

```bash
# Compiler
mvn clean compile

# Exécuter
mvn javafx:run

# Ou utiliser les scripts
# Windows
run.bat

# Linux/Mac
chmod +x run.sh
./run.sh
```

## 📝 Notes Importantes

1. **API de Validation** : Par défaut, utilise Free Dictionary API (anglais). Pour valider des mots français, configurez une API française dans les paramètres.

2. **Base de Données** : Le fichier `baccalaureat.db` est créé automatiquement à la racine du projet au premier lancement.

3. **Configuration** : Le fichier `config.properties` est créé automatiquement avec les valeurs par défaut.

4. **Multijoueur** : 
   - L'hôte doit partager son adresse IP
   - Le port par défaut est 8888
   - Vérifiez les paramètres de pare-feu

## 🎓 Objectifs Pédagogiques Atteints

✅ Conception d'interfaces avec JavaFX  
✅ Gestion des événements utilisateurs  
✅ Accès à une API web (HTTP, JSON)  
✅ Persistance des données dans une base relationnelle (SQLite)  
✅ Développement d'un mode multijoueur distant (sockets TCP)  
✅ Structuration propre d'un projet Java (MVC)  

## 🔮 Améliorations Possibles (Bonus)

- [ ] Export des résultats en PDF/CSV
- [ ] Statistiques (mots les plus utilisés, catégories difficiles)
- [ ] Mode classement avec score cumulé
- [ ] Thèmes graphiques (sombre/clair)
- [ ] Internationalisation (I18N) - français/arabe
- [ ] Sons et animations
- [ ] Support de plusieurs langues pour la validation
- [ ] Interface web pour le multijoueur (WebSockets)

## 👨‍💻 Auteur

Projet développé dans le cadre du Module Java Avancé  
**Pr. Mohammed Reda CHBIHI**
