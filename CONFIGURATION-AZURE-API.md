# Configuration de l'API Azure Inference

Ce document explique comment configurer l'API Azure Inference pour la validation des mots dans l'application Baccalauréat+.

## 📋 Prérequis

1. Un compte Azure avec accès à Azure OpenAI ou Azure Inference
2. Une ressource Azure Inference créée
3. Une clé API générée

## 🔑 Obtenir les Informations d'Authentification

1. Connectez-vous au [Portail Azure](https://portal.azure.com/)
2. Naviguez vers votre ressource Azure Inference
3. Allez dans "Clés et points de terminaison" (Keys and Endpoint)
4. Copiez :
   - L'URL de l'endpoint (par exemple : `https://models.inference.ai.azure.com`)
   - La clé API (API Key)

## ⚙️ Configuration dans l'Application

### Méthode 1 : Via le fichier config.properties

1. Ouvrez le fichier `config.properties` à la racine du projet
2. Ajoutez ou modifiez les lignes suivantes :

```properties
# Azure Inference API
azure.api.url=https://models.inference.ai.azure.com/chat/completions
azure.api.key=VOTRE_CLE_API_ICI
azure.api.enabled=true
azure.api.model=gpt-4
```

**Remplacez :**
- `VOTRE_CLE_API_ICI` par votre clé API Azure
- `gpt-4` par le modèle que vous souhaitez utiliser (ex: `gpt-3.5-turbo`, `gpt-4`, etc.)
- L'URL si votre endpoint est différent

### Méthode 2 : Configuration par défaut

Si le fichier `config.properties` n'existe pas, l'application le créera avec les valeurs par défaut. Vous devrez ensuite modifier :
- `azure.api.key` : Ajoutez votre clé API
- `azure.api.enabled` : Changez à `true` pour activer

## 🔄 Priorité des APIs

L'application utilise les APIs dans cet ordre :

1. **Azure Inference API** (si activée et clé configurée)
2. **API de dictionnaire classique** (si Azure n'est pas activée)
3. **Mode permissif** (si aucune API n'est configurée)

## 📝 Exemple de Configuration Complète

```properties
# Configuration Baccalauréat+
api.url=https://api.dictionaryapi.dev/api/v2/entries/en/{word}
api.enabled=true
game.timer.seconds=300
multiplayer.port=8888

# Firebase (pour le multijoueur)
firebase.url=https://VOTRE_PROJECT_ID-default-rtdb.firebaseio.com/games

# Azure Inference API
azure.api.url=https://models.inference.ai.azure.com/chat/completions
azure.api.key=sk-xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
azure.api.enabled=true
azure.api.model=gpt-4
```

## ✅ Vérification

Pour vérifier que la configuration fonctionne :

1. Lancez l'application
2. Commencez une partie
3. Entrez un mot à valider
4. Si Azure API est activée et fonctionne, vous verrez "Mot validé via Azure API" dans les résultats

## 🔒 Sécurité

⚠️ **Important** : Ne partagez jamais votre clé API publiquement. Le fichier `config.properties` contient des informations sensibles et ne doit pas être commité dans un dépôt Git public.

Ajoutez `config.properties` à votre `.gitignore` :

```
config.properties
```

## 🐛 Dépannage

### Erreur : "Clé API Azure non configurée"
- Vérifiez que `azure.api.key` est défini dans `config.properties`
- Vérifiez que la clé n'est pas vide

### Erreur : "Erreur API Azure: 401"
- Vérifiez que votre clé API est correcte
- Vérifiez que votre clé API n'a pas expiré

### Erreur : "Erreur API Azure: 404"
- Vérifiez que l'URL de l'endpoint est correcte
- Vérifiez que votre ressource Azure est active

### Erreur : "Erreur API Azure: 429"
- Vous avez dépassé la limite de requêtes (rate limit)
- Attendez quelques instants avant de réessayer

### L'API Azure ne répond pas
- Vérifiez votre connexion Internet
- Vérifiez que `azure.api.enabled=true`
- Consultez les logs dans la console pour plus de détails

## 📚 Documentation Azure

- [Documentation Azure OpenAI](https://learn.microsoft.com/en-us/azure/ai-services/openai/)
- [API Reference - Chat Completions](https://learn.microsoft.com/en-us/azure/ai-services/openai/reference#chat-completions)

## 💡 Notes

- L'API Azure Inference est payante (selon votre plan Azure)
- Le service utilise un prompt simple pour valider les mots
- La réponse attendue est "OUI" ou "NON" de la part de l'API
- Le modèle par défaut est `gpt-4`, mais vous pouvez utiliser d'autres modèles supportés
