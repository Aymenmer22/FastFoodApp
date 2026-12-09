# Guide de Deploiement Android - FastFood App

Ce guide explique comment installer l'application sur un ou plusieurs telephones Android,
sans passer par le Play Store.

## Vue d'ensemble

| Methode | Quand l'utiliser | Difficulte |
|---|---|---|
| A. Run depuis Android Studio (USB) | Developpement et tests quotidiens | Facile |
| B. APK debug partageable | Demo, soutenance, installer sur le telephone d'un camarade | Facile |
| C. APK release signe | Version finale du projet a rendre | Moyenne |

Dans tous les cas, l'application a besoin du **backend Spring Boot** et de **MySQL**.
Le telephone doit pouvoir joindre le backend (voir section "Le backend" ci-dessous).

---

## Methode A : Run depuis Android Studio (USB)

1. Telephone : Parametres > A propos > taper 7 fois sur "Numero de build"
2. Options pour les developpeurs > activer **Debogage USB**
3. Brancher le telephone, accepter l'autorisation "Autoriser le debogage USB"
4. Android Studio : choisir le telephone dans la barre du haut, cliquer **Run** (triangle vert)

Chaque modification du code necessite un nouveau Run.

---

## Methode B : APK debug partageable

L'APK debug est signe automatiquement avec une cle de developpement, il s'installe donc directement.

### Generer l'APK

Dans Android Studio : **Build > Build Bundle(s) / APK(s) > Build APK(s)**

Ou en ligne de commande, depuis le dossier `android/` :

```bash
gradlew.bat assembleDebug
```

Le fichier est cree ici :

```
android/app/build/outputs/apk/debug/app-debug.apk
```

### Installer l'APK sur un telephone

- **Par USB** : `adb install -r app-debug.apk`
- **Par transfert** : envoyer `app-debug.apk` par cable, Bluetooth, Drive ou WhatsApp (en document), l'ouvrir sur le telephone et autoriser "Installer des applications inconnues" quand Android le demande.

---

## Methode C : APK release signe

Un APK `release` doit etre signe, sinon Android refuse de l'installer.

### 1. Creer une cle de signature (une seule fois)

Android Studio : **Build > Generate Signed Bundle / APK > APK > Next > Create new...**

Renseigner :
- Key store path : par exemple `C:\Users\Pc Bridge\fastfood-release.jks` (hors du projet)
- un mot de passe pour le keystore et pour la cle (a noter)
- Alias : `fastfood`
- Validity : 25 ans
- Nom/Organisation : vos informations

**Ne jamais commiter le fichier `.jks` ni ses mots de passe** (le `.gitignore` du projet exclut deja `*.jks`).
Si la cle est perdue, il est impossible de publier des mises a jour de la meme application.

### 2. Generer l'APK

Dans l'assistant : choisir le keystore, saisir les mots de passe, selectionner **release**, cocher **V1 et V2** (Signature Versions), puis **Create**.

Le fichier est cree ici :

```
android/app/release/app-release.apk
```

### 3. Installer

Comme pour la methode B (transfert ou `adb install -r app-release.apk`).

---

## Le backend : ce que le telephone doit pouvoir joindre

L'application contient l'adresse du backend dans
`android/app/src/main/java/com/fastfood/app/network/ApiClient.java` :

```java
private static final String BASE_URL = "http://10.0.2.2:8080/";
```

| Situation | Valeur de BASE_URL |
|---|---|
| Emulateur Android | `http://10.0.2.2:8080/` |
| Telephone sur le meme Wi-Fi que le PC | `http://IP_DU_PC:8080/` (ex. `http://192.168.1.45:8080/`) |
| Backend heberge en ligne | `https://votre-domaine.com/` |

**Important :** l'adresse est compilee dans l'APK. Si l'IP du PC change (Wi-Fi different, redemarrage de la box),
l'APK deja installe ne fonctionnera plus : il faut modifier `BASE_URL` puis regenerer et reinstaller l'APK.

### Pour une demo en soutenance

Le plus fiable est de creer un **partage de connexion** depuis un telephone, de connecter le PC dessus,
puis de relever l'IP du PC (`ipconfig`) avant de generer l'APK. Cela evite les reseaux qui isolent les appareils
(Wi-Fi d'ecole, de salle, etc.).

Checklist avant la demo :

1. WampServer demarre (icone verte), base `fastfood_db` importee (17 produits, 5 categories)
2. Backend lance dans IntelliJ (`Started FastFoodApiApplication`)
3. Pare-feu : port 8080 ouvert (`netsh advfirewall firewall add rule name="Spring Boot 8080" dir=in action=allow protocol=TCP localport=8080 profile=any`, en administrateur)
4. Navigateur du telephone : `http://IP_DU_PC:8080/api/categories` affiche du JSON
5. Compte `admin@fastfood.com` cree dans Firebase **et** insere dans MySQL avec le meme UID

---

## Firebase en dehors de l'emulateur

- `google-services.json` doit etre dans `android/app/` **avant** de generer l'APK
- Authentication > Sign-in method : **Email/Password** active
- Pour un APK **release** signe avec votre propre cle, Firebase n'exige pas d'empreinte SHA pour l'authentification
  par email/mot de passe, donc rien de plus a configurer

---

## Deploiement en production (optionnel)

Pour que l'application fonctionne sans votre PC :

1. **Backend** : heberger le projet Spring Boot (Render, Railway, un VPS...) avec `mvn clean package`,
   puis lancer `java -jar target/fastfood-api-1.0.0.jar`
2. **Base de donnees** : MySQL heberge (service gere ou conteneur), puis adapter
   `spring.datasource.url`, `username` et `password` dans `application.properties`
   (de preference via variables d'environnement)
3. **HTTPS** : utiliser une URL `https://...` dans `BASE_URL`
4. **Securite** : le backend actuel n'a pas d'authentification sur ses endpoints. Avant toute mise en ligne publique,
   ajouter la verification du jeton Firebase (Spring Security) et restreindre CORS. Pour un projet universitaire
   en reseau local, ce n'est pas necessaire.

---

## Problemes frequents

| Probleme | Cause / solution |
|---|---|
| "Application non installee" | Une ancienne version signee avec une autre cle existe : la desinstaller d'abord |
| "Installation bloquee" | Autoriser "Sources inconnues" pour l'application utilisee pour ouvrir l'APK |
| `failed to connect` dans l'app | IP incorrecte dans `BASE_URL`, backend arrete, pare-feu, ou telephone sur un autre reseau |
| Ecran blanc ou fermeture au lancement | `google-services.json` manquant ou nom de package different de `com.fastfood.app` |
| L'APK release ne s'installe pas | Il n'est pas signe : refaire la methode C |
| L'IP a change depuis la derniere fois | Modifier `BASE_URL`, regenerer l'APK, reinstaller |
