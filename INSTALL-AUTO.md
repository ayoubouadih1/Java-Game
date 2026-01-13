# Installation Automatique - Java et Maven

## 🚀 Méthode Rapide (Recommandée)

### Étape 1 : Installer Chocolatey

1. **Ouvrez PowerShell en tant qu'administrateur** :
   - Clic droit sur le menu Démarrer
   - Sélectionnez "Windows PowerShell (Admin)" ou "Terminal (Admin)"

2. **Exécutez le script d'installation de Chocolatey** :
   ```powershell
   cd C:\Users\DELL\Desktop\javagame
   .\install-chocolatey.ps1
   ```

### Étape 2 : Installer Java et Maven

Une fois Chocolatey installé, exécutez :

```powershell
.\install-dependencies.ps1
```

Ou directement :
```powershell
choco install openjdk17 maven -y
```

### Étape 3 : Redémarrer PowerShell

Fermez et rouvrez PowerShell (pas besoin d'admin cette fois).

### Étape 4 : Vérifier l'installation

```powershell
java -version
mvn --version
```

### Étape 5 : Exécuter le projet

```powershell
cd C:\Users\DELL\Desktop\javagame
mvn clean javafx:run
```

## 📝 Instructions Détaillées

### Si Chocolatey n'est pas disponible

1. **Installer Java JDK 17** :
   - Téléchargez depuis : https://adoptium.net/temurin/releases/?version=17
   - Choisissez "Windows x64 Installer"
   - Installez en suivant l'assistant
   - Java sera automatiquement ajouté au PATH

2. **Installer Maven** :
   - Téléchargez depuis : https://maven.apache.org/download.cgi
   - Téléchargez "apache-maven-3.9.x-bin.zip"
   - Extrayez dans `C:\Program Files\Apache\maven`
   - Ajoutez `C:\Program Files\Apache\maven\bin` au PATH système

3. **Ajouter au PATH** :
   - Ouvrez "Variables d'environnement"
   - Dans "Variables système", trouvez "Path"
   - Cliquez "Modifier" → "Nouveau"
   - Ajoutez le chemin vers Maven (ex: `C:\Program Files\Apache\maven\bin`)
   - Cliquez "OK" partout

4. **Redémarrer PowerShell** et vérifier :
   ```powershell
   java -version
   mvn --version
   ```

## ✅ Vérification

Exécutez le script de vérification :
```powershell
.\check-installation.ps1
```

Tous les éléments doivent être marqués "OK".

## 🎮 Exécuter le Projet

Une fois tout installé :
```powershell
mvn clean javafx:run
```

Ou utilisez le script :
```powershell
.\run.bat
```
