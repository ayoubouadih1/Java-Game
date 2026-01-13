# 🚀 Guide Rapide d'Installation

## Méthode la Plus Simple

### Option 1 : Script Automatique (Recommandé)

1. **Clic droit** sur `install-all.bat`
2. Sélectionnez **"Exécuter en tant qu'administrateur"**
3. Attendez la fin de l'installation
4. **Redémarrez PowerShell**
5. Exécutez : `mvn clean javafx:run`

### Option 2 : Installation Manuelle avec Chocolatey

1. Ouvrez **PowerShell en tant qu'administrateur**

2. Installez Chocolatey :
   ```powershell
   Set-ExecutionPolicy Bypass -Scope Process -Force
   [System.Net.ServicePointManager]::SecurityProtocol = [System.Net.ServicePointManager]::SecurityProtocol -bor 3072
   iex ((New-Object System.Net.WebClient).DownloadString('https://community.chocolatey.org/install.ps1'))
   ```

3. Installez Java et Maven :
   ```powershell
   choco install openjdk17 maven -y
   ```

4. Redémarrez PowerShell et exécutez :
   ```powershell
   cd C:\Users\DELL\Desktop\javagame
   mvn clean javafx:run
   ```

### Option 3 : Téléchargement Manuel

Si vous préférez installer manuellement :

1. **Java JDK 17** :
   - Téléchargez : https://adoptium.net/temurin/releases/?version=17
   - Installez le fichier `.msi`
   - Java sera ajouté au PATH automatiquement

2. **Maven** :
   - Téléchargez : https://maven.apache.org/download.cgi
   - Extrayez `apache-maven-3.9.x-bin.zip` dans `C:\Program Files\Apache\maven`
   - Ajoutez `C:\Program Files\Apache\maven\bin` au PATH système

3. Redémarrez PowerShell et vérifiez :
   ```powershell
   java -version
   mvn --version
   ```

## ✅ Vérification

Après installation, exécutez :
```powershell
.\check-installation.ps1
```

## 🎮 Lancer le Projet

```powershell
mvn clean javafx:run
```

Ou :
```powershell
.\run.bat
```

## ❓ Problèmes ?

- **"mvn n'est pas reconnu"** : Redémarrez PowerShell après installation
- **Erreurs de compilation** : Vérifiez votre connexion Internet (Maven télécharge des dépendances)
- **JavaFX ne démarre pas** : Vérifiez que Java 17+ est installé
