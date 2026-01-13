# Migration vers Firebase - Résumé des Changements

## 📋 Vue d'ensemble

L'application a été migrée des sockets Java vers Firebase Realtime Database pour le mode multijoueur. Cette migration simplifie la configuration réseau et permet de jouer avec des joueurs situés n'importe où dans le monde sans configuration de ports/firewall.

## 🔄 Fichiers Modifiés

### 1. `pom.xml`
- **Ajout** : Dépendance Firebase Admin SDK (version 9.2.0)
- **Ligne** : Dépendance ajoutée pour Firebase

### 2. Nouveaux Fichiers Créés

#### `src/main/java/com/baccalaureat/service/FirebaseMultiplayerService.java`
- **Nouveau service** qui remplace `MultiplayerService`
- Gère la création/rejoindre de parties via Firebase
- Utilise l'API REST de Firebase Realtime Database
- Écoute les changements en temps réel via polling
- Gère la synchronisation des scores et des réponses

#### `CONFIGURATION-FIREBASE.md`
- Document complet avec les instructions pour configurer Firebase
- Étapes détaillées de création de projet
- Configuration des règles de sécurité
- Guide de dépannage

### 3. Fichiers Modifiés

#### `src/main/java/com/baccalaureat/controller/MultiplayerController.java`
- **Changements** :
  - Utilise `FirebaseMultiplayerService` au lieu de `MultiplayerService`
  - Remplace les champs IP/Port par un champ de code de partie
  - Gère les événements Firebase (joueur rejoint, partie démarrée, etc.)
  - Bouton "Commencer" transformé en "Démarrer la partie" pour l'hôte

#### `src/main/java/com/baccalaureat/controller/GameController.java`
- **Changements** :
  - Ajout de `setMultiplayerService()` pour intégrer Firebase
  - Gère l'envoi des réponses au serveur Firebase
  - Affiche les résultats multijoueur avec les scores comparés
  - Écoute les événements de fin de partie

#### `src/main/resources/com/baccalaureat/view/multiplayer.fxml`
- **Changements** :
  - Suppression des champs "Adresse de l'hôte" et "Port"
  - Ajout d'un seul champ "Code de la partie"
  - Le code est généré automatiquement pour l'hôte
  - Le code doit être entré pour rejoindre une partie

#### `src/main/java/com/baccalaureat/util/ConfigManager.java`
- **Changements** :
  - Ajout de `getFirebaseUrl()` et `setFirebaseUrl()`
  - Propriété `firebase.url` dans `config.properties`

### 4. Fichiers Non Modifiés (mais toujours utilisables)

#### `src/main/java/com/baccalaureat/service/MultiplayerService.java`
- **Status** : Ancien service basé sur les sockets
- **Action** : Peut être supprimé si vous n'en avez plus besoin
- **Note** : Conservé pour référence, mais n'est plus utilisé

## 🚀 Ce que Vous Devez Faire

### Étape 1 : Configurer Firebase

Suivez les instructions détaillées dans `CONFIGURATION-FIREBASE.md` :

1. Créer un projet Firebase
2. Créer une Realtime Database
3. Copier l'URL de la base de données
4. Configurer les règles de sécurité
5. Mettre à jour `config.properties` avec l'URL Firebase

### Étape 2 : Compiler le Projet

```bash
mvn clean install
```

Ou si vous utilisez un IDE :
- Rechargez les dépendances Maven
- Compilez le projet

### Étape 3 : Tester

1. Lancez l'application
2. Allez dans "Mode Multijoueur"
3. Créez une partie (vous obtiendrez un code)
4. Sur un autre appareil/instance, rejoignez avec le code
5. L'hôte clique sur "Démarrer la partie"
6. Jouez et vérifiez que les scores se synchronisent

## 🔧 Configuration Requise

### Dans `config.properties`

Ajoutez/modifiez cette ligne :
```properties
firebase.url=https://VOTRE_PROJECT_ID-default-rtdb.firebaseio.com/games
```

Remplacez `VOTRE_PROJECT_ID` par votre ID de projet Firebase.

## 📊 Comment ça Fonctionne Maintenant

### Flux de Création de Partie (Hôte)

1. L'utilisateur entre son nom et clique sur "Commencer"
2. Un code de partie est généré (ex: `ABC12`)
3. Le code est affiché et la partie est créée sur Firebase
4. L'application attend qu'un joueur rejoigne
5. Quand un joueur rejoint, le bouton devient "Démarrer la partie"
6. L'hôte clique pour démarrer
7. Les deux joueurs reçoivent la lettre et commencent à jouer

### Flux de Rejoindre une Partie

1. L'utilisateur entre son nom et le code de partie
2. Clique sur "Commencer"
3. L'application rejoint la partie sur Firebase
4. Attend que l'hôte démarre la partie
5. Quand l'hôte démarre, reçoit la lettre et commence à jouer

### Synchronisation en Temps Réel

- Les changements sont détectés via polling (vérification toutes les secondes)
- Quand un joueur termine, ses réponses sont envoyées à Firebase
- Quand les deux joueurs ont terminé, les scores finaux sont comparés
- Le gagnant est déterminé et affiché aux deux joueurs

## ⚠️ Notes Importantes

1. **Connexion Internet requise** : Firebase nécessite une connexion Internet active
2. **Latence** : Le polling peut avoir une latence d'environ 1 seconde
3. **Sécurité** : Les règles actuelles permettent à tout le monde de lire/écrire. Pour la production, configurez l'authentification Firebase
4. **Code de partie** : Le code est généré aléatoirement et affiché. Les joueurs doivent le partager manuellement

## 🐛 Dépannage

### Le code n'apparaît pas
- Vérifiez la configuration Firebase dans `config.properties`
- Vérifiez votre connexion Internet
- Consultez la console Java pour les erreurs

### Impossible de rejoindre une partie
- Vérifiez que le code est correct (sensible à la casse)
- Vérifiez que la partie existe toujours dans Firebase
- Vérifiez que la partie n'est pas déjà complète (max 2 joueurs)

### Les scores ne se synchronisent pas
- Vérifiez que les deux joueurs sont connectés
- Vérifiez les règles de sécurité Firebase
- Consultez les logs dans la console Java

## 📝 Fichiers à Supprimer (Optionnel)

Si vous êtes sûr que tout fonctionne avec Firebase, vous pouvez supprimer :
- `src/main/java/com/baccalaureat/service/MultiplayerService.java` (l'ancien service)

## 🎯 Avantages de Firebase

1. **Pas de configuration réseau** : Plus besoin d'ouvrir des ports ou configurer le firewall
2. **Jeu à distance** : Les joueurs peuvent être n'importe où dans le monde
3. **Simplicité** : Un simple code suffit pour rejoindre
4. **Scalabilité** : Firebase gère la charge
5. **Fiabilité** : Infrastructure Google

## 📚 Documentation

- Voir `CONFIGURATION-FIREBASE.md` pour la configuration détaillée
- Voir le code source de `FirebaseMultiplayerService.java` pour comprendre l'implémentation
