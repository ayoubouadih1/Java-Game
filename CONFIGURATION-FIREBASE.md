# Configuration Firebase pour le Mode Multijoueur

Ce document explique comment configurer Firebase Realtime Database pour le mode multijoueur de l'application Baccalauréat+.

## 📋 Prérequis

1. Un compte Google (Gmail)
2. Accès à Internet pour créer le projet Firebase

## 🚀 Étapes de Configuration

### Étape 1: Créer un Projet Firebase

1. Allez sur [Firebase Console](https://console.firebase.google.com/)
2. Cliquez sur **"Ajouter un projet"** ou **"Add project"**
3. Entrez un nom de projet (ex: `baccalaureat-game`)
4. Cliquez sur **"Continuer"** / **"Continue"**
5. Désactivez Google Analytics (optionnel, vous pouvez le laisser activé)
6. Cliquez sur **"Créer le projet"** / **"Create project"**
7. Attendez la création du projet (quelques secondes)

### Étape 2: Créer une Realtime Database

1. Dans la console Firebase, cliquez sur **"Realtime Database"** dans le menu de gauche
2. Cliquez sur **"Créer une base de données"** / **"Create database"**
3. Sélectionnez l'emplacement géographique le plus proche (ex: `europe-west1` pour la France)
4. Pour les règles de sécurité, choisissez **"Mode test"** / **"Test mode"** (nous les modifierons plus tard)
5. Cliquez sur **"Activer"** / **"Enable"**

### Étape 3: Récupérer l'URL de la Base de Données

1. Une fois la base créée, vous verrez une page avec l'URL de votre base de données
2. L'URL ressemble à : `https://VOTRE_PROJECT_ID-default-rtdb.firebaseio.com`
3. **Copiez cette URL complète** - vous en aurez besoin à l'étape suivante

### Étape 4: Configurer les Règles de Sécurité

1. Dans l'onglet **"Règles"** / **"Rules"** de Realtime Database
2. Remplacez les règles par défaut par ceci :

```json
{
  "rules": {
    "games": {
      ".read": true,
      ".write": true,
      "$gameId": {
        ".validate": "newData.hasChildren(['gameId', 'letter', 'status', 'players'])",
        "players": {
          "$playerId": {
            ".validate": "newData.hasChildren(['name', 'isHost'])"
          }
        }
      }
    }
  }
}
```

3. Cliquez sur **"Publier"** / **"Publish"**

⚠️ **Note de sécurité** : Ces règles permettent à n'importe qui de lire/écrire dans la base de données. Pour un environnement de production, vous devriez implémenter une authentification Firebase.

### Étape 5: Configurer l'Application

1. Ouvrez le fichier `config.properties` à la racine du projet
2. Trouvez la ligne `firebase.url=`
3. Remplacez `YOUR_PROJECT_ID` par votre ID de projet Firebase
   - Exemple : `firebase.url=https://baccalaureat-game-default-rtdb.firebaseio.com/games`

Si le fichier `config.properties` n'existe pas encore :

1. Lancez l'application une fois (elle créera le fichier automatiquement)
2. Modifiez ensuite le fichier comme indiqué ci-dessus

## ✅ Vérification

Pour vérifier que tout fonctionne :

1. Lancez l'application
2. Allez dans "Mode Multijoueur"
3. Créez une partie - un code devrait être généré
4. Vérifiez dans Firebase Console → Realtime Database → Data que votre partie apparaît

## 🔧 Dépannage

### Erreur : "Partie introuvable"
- Vérifiez que l'URL Firebase dans `config.properties` est correcte
- Vérifiez que la base de données est activée dans Firebase Console
- Vérifiez votre connexion Internet

### Erreur : "Permission denied"
- Vérifiez que les règles de sécurité sont correctement configurées
- Assurez-vous d'avoir cliqué sur "Publier" après modification des règles

### La partie ne se crée pas
- Vérifiez la console Java pour les messages d'erreur
- Vérifiez que l'URL Firebase est bien au format : `https://PROJECT_ID-default-rtdb.firebaseio.com/games`

## 📝 Structure des Données Firebase

Les parties sont stockées sous cette structure :

```
games/
  └── GAME_CODE/
      ├── gameId: "ABC12"
      ├── letter: "A"
      ├── status: "waiting" | "started" | "finished"
      ├── createdAt: 1234567890
      ├── hostId: "uuid-du-joueur-hote"
      ├── categories/
      │   └── [categoryId]/
      │       ├── id: 1
      │       └── name: "Ville"
      └── players/
          ├── [playerId1]/
          │   ├── name: "Joueur 1"
          │   ├── isHost: true
          │   ├── joinedAt: 1234567890
          │   ├── finished: false
          │   ├── score: 5
          │   └── answers/
          └── [playerId2]/
              ├── name: "Joueur 2"
              ├── isHost: false
              ├── joinedAt: 1234567890
              ├── finished: true
              ├── score: 3
              └── answers/
```

## 🔒 Sécurité (Production)

Pour un déploiement en production :

1. Activez Firebase Authentication
2. Modifiez les règles pour exiger l'authentification :
```json
{
  "rules": {
    "games": {
      ".read": "auth != null",
      ".write": "auth != null"
    }
  }
}
```

3. Intégrez Firebase Auth dans l'application Java (nécessite des modifications supplémentaires)

## 📚 Ressources

- [Documentation Firebase Realtime Database](https://firebase.google.com/docs/database)
- [REST API Firebase](https://firebase.google.com/docs/reference/rest/database)
- [Règles de sécurité Firebase](https://firebase.google.com/docs/database/security)
