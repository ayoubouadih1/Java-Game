# Baccalauréat+ - لعبة الحروف

Application desktop Java avec JavaFX pour jouer au jeu du Baccalauréat (لعبة الحروف) en mode solo ou multijoueur.

## 🎮 Fonctionnalités

- **Mode Solo** : Jouez seul avec une lettre aléatoire
- **Mode Multijoueur** : Créez ou rejoignez une partie à distance via TCP sockets
- **Gestion des catégories** : Ajoutez, modifiez ou supprimez des catégories personnalisées
- **Validation automatique** : Les mots sont validés via une API web (Free Dictionary API par défaut)
- **Cache local** : Les mots validés sont stockés dans une base SQLite pour éviter les appels API répétés
- **Timer configurable** : Chronomètre pour limiter le temps de jeu
- **Interface moderne** : Interface JavaFX ergonomique et intuitive

## 📋 Prérequis

- Java 17 ou supérieur
- Maven 3.6 ou supérieur

## 🚀 Installation et Exécution

### 1. Cloner ou télécharger le projet

```bash
cd javagame
```

### 2. Compiler le projet avec Maven

```bash
mvn clean compile
```

### 3. Exécuter l'application

```bash
mvn javafx:run
```

Ou si vous préférez créer un JAR exécutable :

```bash
mvn clean package
java -jar target/baccalaureat-plus-1.0.0.jar
```

## ⚙️ Configuration

Un fichier `config.properties` est créé automatiquement au premier lancement avec les paramètres suivants :

- **api.url** : URL de l'API de validation (par défaut: Free Dictionary API)
- **api.enabled** : Activer/désactiver la validation API
- **multiplayer.port** : Port pour le mode multijoueur (par défaut: 8888)
- **game.timer.seconds** : Durée du jeu en secondes (par défaut: 300 = 5 minutes)

Vous pouvez modifier ces paramètres depuis l'interface dans "Paramètres" ou directement dans le fichier `config.properties`.

## 🎯 Utilisation

### Mode Solo

1. Cliquez sur "Mode Solo"
2. Une lettre aléatoire est attribuée
3. Remplissez les catégories avec des mots commençant par cette lettre
4. Cliquez sur "Valider les Réponses" ou attendez la fin du timer
5. Consultez vos résultats

### Mode Multijoueur

#### Créer une partie (Hôte)

1. Cliquez sur "Mode Multijoueur"
2. Sélectionnez "Créer une partie (Hôte)"
3. Entrez votre nom
4. Cliquez sur "Commencer"
5. Partagez votre adresse IP et le port avec les autres joueurs

#### Rejoindre une partie

1. Cliquez sur "Mode Multijoueur"
2. Sélectionnez "Rejoindre une partie"
3. Entrez votre nom
4. Entrez l'adresse IP de l'hôte et le port
5. Cliquez sur "Commencer"

### Gérer les Catégories

1. Cliquez sur "Gérer les Catégories"
2. Pour ajouter : Entrez un nom et cliquez sur "Ajouter"
3. Pour modifier : Sélectionnez une catégorie, modifiez le nom et cliquez sur "Modifier"
4. Pour supprimer : Sélectionnez une catégorie et cliquez sur "Supprimer"

## 🗄️ Base de données

L'application utilise SQLite pour stocker :
- Les catégories personnalisées
- Les mots validés (cache local)
- Les sessions de jeu et résultats

La base de données est créée automatiquement dans le fichier `baccalaureat.db` à la racine du projet.

## 🌐 API de Validation

Par défaut, l'application utilise l'API Free Dictionary (https://api.dictionaryapi.dev/) qui est gratuite et ne nécessite pas de clé API.

Vous pouvez configurer une autre API dans les paramètres. L'URL doit contenir `{word}` qui sera remplacé par le mot à valider.

Exemples d'APIs compatibles :
- Free Dictionary API : `https://api.dictionaryapi.dev/api/v2/entries/en/{word}`
- Wiktionary API : `https://en.wiktionary.org/api/rest_v1/page/definition/{word}`

## 📁 Structure du Projet

```
javagame/
├── src/
│   ├── main/
│   │   ├── java/com/baccalaureat/
│   │   │   ├── Main.java                    # Point d'entrée
│   │   │   ├── controller/                  # Contrôleurs MVC
│   │   │   ├── model/                       # Modèles de données
│   │   │   ├── dao/                         # Accès aux données
│   │   │   ├── service/                     # Services métier
│   │   │   └── util/                        # Utilitaires
│   │   └── resources/com/baccalaureat/view/ # Fichiers FXML
│   └── test/
├── pom.xml                                  # Configuration Maven
└── README.md
```

## 🛠️ Technologies Utilisées

- **Java 17** : Langage de programmation
- **JavaFX 21** : Framework d'interface graphique
- **SQLite** : Base de données embarquée
- **OkHttp** : Client HTTP pour les appels API
- **Gson** : Parsing JSON
- **Maven** : Gestion des dépendances

## 🐛 Dépannage

### L'application ne démarre pas

- Vérifiez que Java 17+ est installé : `java -version`
- Vérifiez que Maven est installé : `mvn -version`
- Vérifiez que les dépendances sont téléchargées : `mvn dependency:resolve`

### La validation API ne fonctionne pas

- Vérifiez votre connexion Internet
- Vérifiez l'URL de l'API dans les paramètres
- Certaines APIs peuvent avoir des limites de taux, attendez quelques secondes

### Le mode multijoueur ne fonctionne pas

- Vérifiez que le port n'est pas déjà utilisé
- Vérifiez les paramètres de pare-feu
- Assurez-vous que tous les joueurs sont sur le même réseau ou que le port est ouvert

## 📝 Notes

- Les mots sont validés en anglais par défaut (API Free Dictionary)
- Pour valider des mots en français, vous devrez configurer une API française
- La base de données SQLite est locale et ne nécessite pas d'installation supplémentaire

## 👨‍💻 Auteur

Projet développé dans le cadre du Module Java Avancé - Pr. Mohammed Reda CHBIHI

## 📄 Licence

Ce projet est un projet éducatif.
