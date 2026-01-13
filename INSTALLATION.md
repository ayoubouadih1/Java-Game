# Guide d'Installation - Baccalauréat+

## 📋 Prérequis

Pour exécuter ce projet, vous devez installer :

1. **Java Development Kit (JDK) 17 ou supérieur**
2. **Apache Maven 3.6 ou supérieur**

## 🔧 Installation sur Windows

### Étape 1 : Installer Java JDK 17+

1. Téléchargez Java JDK 17 depuis : https://adoptium.net/ ou https://www.oracle.com/java/technologies/downloads/
2. Installez le JDK
3. Ajoutez Java au PATH système :
   - Ouvrez "Variables d'environnement" dans Windows
   - Ajoutez le chemin vers `bin` du JDK (ex: `C:\Program Files\Java\jdk-17\bin`)
   - Vérifiez avec : `java -version` dans PowerShell

### Étape 2 : Installer Maven

1. Téléchargez Maven depuis : https://maven.apache.org/download.cgi
2. Extrayez l'archive dans un dossier (ex: `C:\Program Files\Apache\maven`)
3. Ajoutez Maven au PATH :
   - Ajoutez le chemin vers `bin` de Maven (ex: `C:\Program Files\Apache\maven\bin`)
   - Vérifiez avec : `mvn --version` dans PowerShell

### Étape 3 : Exécuter le projet

Une fois Java et Maven installés, exécutez :

```powershell
# Dans le dossier du projet
mvn clean javafx:run
```

Ou utilisez le script :
```powershell
.\run.bat
```

## 🚀 Alternative : Utiliser un IDE

### Option 1 : IntelliJ IDEA

1. Ouvrez IntelliJ IDEA
2. File → Open → Sélectionnez le dossier `javagame`
3. IntelliJ détectera automatiquement le projet Maven
4. Attendez que Maven télécharge les dépendances
5. Exécutez `Main.java` (clic droit → Run)

### Option 2 : Eclipse

1. Ouvrez Eclipse
2. File → Import → Maven → Existing Maven Projects
3. Sélectionnez le dossier `javagame`
4. Attendez que Maven télécharge les dépendances
5. Exécutez `Main.java`

### Option 3 : VS Code

1. Installez l'extension "Extension Pack for Java"
2. Ouvrez le dossier `javagame`
3. VS Code détectera le projet Maven
4. Exécutez `Main.java`

## ✅ Vérification de l'Installation

Vérifiez que tout est installé correctement :

```powershell
# Vérifier Java
java -version
# Devrait afficher : openjdk version "17.x.x" ou similaire

# Vérifier Maven
mvn --version
# Devrait afficher : Apache Maven 3.x.x
```

## 🐛 Problèmes Courants

### "java n'est pas reconnu"
- Java n'est pas dans le PATH
- Redémarrez PowerShell après avoir modifié le PATH
- Vérifiez que Java est installé : `where java` (doit retourner un chemin)

### "mvn n'est pas reconnu"
- Maven n'est pas dans le PATH
- Redémarrez PowerShell après avoir modifié le PATH
- Vérifiez que Maven est installé : `where mvn` (doit retourner un chemin)

### Erreurs de compilation
- Vérifiez que vous êtes dans le bon dossier (celui contenant `pom.xml`)
- Vérifiez votre connexion Internet (Maven doit télécharger les dépendances)
- Essayez : `mvn clean install`

## 📞 Besoin d'aide ?

Si vous rencontrez des problèmes :
1. Vérifiez que Java 17+ et Maven sont installés
2. Vérifiez que les deux sont dans le PATH
3. Redémarrez votre terminal/PowerShell
4. Essayez de compiler : `mvn clean compile`
