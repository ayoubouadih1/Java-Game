# Instructions pour pousser le code vers GitHub

## Étapes pour committer et pousser vers https://github.com/ayoubouadih1/Java-Game

### 1. Vérifier que Git est installé
```bash
git --version
```

### 2. Initialiser le dépôt Git (si pas déjà fait)
```bash
cd c:\Users\DELL\Desktop\javagame
git init
```

### 3. Vérifier le remote
```bash
git remote -v
```

### 4. Ajouter le remote GitHub (si nécessaire)
```bash
git remote add origin https://github.com/ayoubouadih1/Java-Game.git
```

Ou si le remote existe déjà :
```bash
git remote set-url origin https://github.com/ayoubouadih1/Java-Game.git
```

### 5. Ajouter tous les fichiers
```bash
git add .
```

### 6. Vérifier les fichiers à committer
```bash
git status
```

### 7. Créer le commit
```bash
git commit -m "Initial commit: Application Baccalauréat+ avec JavaFX, SQLite, Firebase et Azure API"
```

### 8. Pousser vers GitHub
```bash
git branch -M main
git push -u origin main
```

**Note :** Si c'est la première fois, GitHub vous demandera vos identifiants (username et token d'accès personnel).

---

## Script batch automatique (Windows)

Créez un fichier `push-to-github.bat` avec ce contenu :

```batch
@echo off
echo Initialisation Git...
git init

echo Ajout du remote...
git remote add origin https://github.com/ayoubouadih1/Java-Game.git 2>nul
git remote set-url origin https://github.com/ayoubouadih1/Java-Game.git

echo Ajout des fichiers...
git add .

echo Commit...
git commit -m "Initial commit: Application Baccalauréat+ complète"

echo Push vers GitHub...
git branch -M main
git push -u origin main

pause
```

---

## Important : Fichiers exclus

Le fichier `.gitignore` exclut déjà :
- `config.properties` (contient les clés API)
- `baccalaureat.db` (base de données)
- `target/` (fichiers compilés)
- Fichiers IDE

Ces fichiers sensibles ne seront PAS commités.

---

## Authentification GitHub

Si vous utilisez HTTPS, GitHub nécessite un **Personal Access Token** au lieu d'un mot de passe :

1. Allez sur GitHub → Settings → Developer settings → Personal access tokens → Tokens (classic)
2. Créez un nouveau token avec les permissions `repo`
3. Utilisez ce token comme mot de passe lors du push
