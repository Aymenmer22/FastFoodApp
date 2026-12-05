# Guide de Configuration - FastFood App

## Prérequis

### Logiciels nécessaires
- **Android Studio** Hedgehog (2023.1) ou plus récent
- **JDK 17** (inclus avec Android Studio)
- **MySQL 8.0** ou plus récent
- **MySQL Workbench** (optionnel, pour visualiser la BDD)
- **Postman** (pour tester l'API)
- **Git**

---

## Étape 1 : Configuration de la Base de Données MySQL

### 1.1 Installer MySQL
Installer MySQL Server 8.0 sur votre machine.

### 1.2 Créer la base de données
Ouvrir MySQL Workbench ou le terminal MySQL et exécuter le script :

```sql
source database/fastfood_db.sql
```

Ou copier-coller le contenu du fichier `database/fastfood_db.sql` dans MySQL Workbench.

### 1.3 Vérifier la création
```sql
USE fastfood_db;
SHOW TABLES;
SELECT COUNT(*) FROM produit;
SELECT COUNT(*) FROM categorie;
```

Résultat attendu : 6 tables, 17 produits, 5 catégories.

---

## Étape 2 : Configuration du Backend Spring Boot

### 2.1 Ouvrir le projet backend
Ouvrir le dossier `backend/` dans IntelliJ IDEA ou un autre IDE Java.

### 2.2 Configurer la connexion MySQL
Modifier le fichier `backend/src/main/resources/application.properties` :

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/fastfood_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=VOTRE_USERNAME_MYSQL
spring.datasource.password=VOTRE_MOT_DE_PASSE_MYSQL
```

### 2.3 Lancer le backend
```bash
cd backend
mvn spring-boot:run
```

Le serveur démarre sur `http://localhost:8080`.

### 2.4 Tester avec Postman

**Test 1 : Lister les catégories**
```
GET http://localhost:8080/api/categories
```
Réponse attendue : tableau JSON de 5 catégories.

**Test 2 : Lister les produits disponibles**
```
GET http://localhost:8080/api/produits/disponibles
```
Réponse attendue : tableau JSON de 17 produits.

**Test 3 : Créer un client**
```
POST http://localhost:8080/api/clients
Content-Type: application/json

{
  "nom": "Test",
  "prenom": "User",
  "email": "test@email.com",
  "telephone": "0600000000",
  "firebaseUid": "test_uid_123",
  "adresse": "10 Rue Test, Alger"
}
```

**Test 4 : Créer une commande**
```
POST http://localhost:8080/api/achats
Content-Type: application/json

{
  "idClient": 1,
  "modeReception": "LIVRAISON",
  "adresseLivraison": "12 Rue de la Paix, Alger",
  "details": [
    {"idProduit": 1, "quantite": 2},
    {"idProduit": 14, "quantite": 3}
  ]
}
```

**Test 5 : Changer le statut d'une commande**
```
PUT http://localhost:8080/api/achats/1/statut
Content-Type: application/json

{"statut": "PRETE"}
```

**Test 6 : Statistiques du dashboard**
```
GET http://localhost:8080/api/ventes/statistiques
```

---

## Étape 3 : Configuration Firebase

### 3.1 Créer un projet Firebase
1. Aller sur [Firebase Console](https://console.firebase.google.com)
2. Cliquer "Ajouter un projet"
3. Nom du projet : **FastFoodApp**
4. Désactiver Google Analytics (optionnel pour ce projet)
5. Cliquer "Créer un projet"

### 3.2 Ajouter une application Android
1. Dans la console Firebase, cliquer l'icône Android
2. Nom du package : `com.fastfood.app`
3. Surnom : FastFood App
4. Cliquer "Enregistrer l'application"
5. **Télécharger le fichier `google-services.json`**
6. Placer ce fichier dans `android/app/google-services.json`

### 3.3 Activer Firebase Authentication
1. Dans Firebase Console → Authentication → Sign-in method
2. Activer **Email/Password**
3. Cliquer "Enregistrer"

### 3.4 Activer Firebase Storage
1. Dans Firebase Console → Storage
2. Cliquer "Commencer"
3. Choisir le mode **test** (pour le développement)
4. Sélectionner un emplacement (europe-west1 recommandé)
5. Cliquer "Terminé"

### 3.5 Créer le compte administrateur
1. Dans Firebase Console → Authentication → Users
2. Cliquer "Ajouter un utilisateur"
3. Email : `admin@fastfood.com`
4. Mot de passe : choisir un mot de passe sécurisé
5. Cliquer "Ajouter"
6. **Noter le UID** généré par Firebase

Ensuite, insérer l'admin dans MySQL :
```sql
INSERT INTO client (nom, prenom, email, telephone, firebase_uid, adresse)
VALUES ('Admin', 'FastFood', 'admin@fastfood.com', '0000000000', 'LE_UID_FIREBASE', 'Restaurant FastFood');
```

---

## Étape 4 : Configuration de l'Application Android

### 4.1 Ouvrir le projet Android
Ouvrir le dossier `android/` dans Android Studio.

### 4.2 Vérifier google-services.json
S'assurer que le fichier `google-services.json` est bien placé dans `android/app/`.

### 4.3 Configurer l'URL du backend
Si le backend tourne sur votre machine locale :

**Pour l'émulateur Android** (par défaut) :
```java
// Dans ApiClient.java, l'URL est déjà configurée pour l'émulateur :
private static final String BASE_URL = "http://10.0.2.2:8080/";
```
`10.0.2.2` est l'alias de `localhost` de la machine hôte depuis l'émulateur Android.

**Pour un appareil physique sur le même réseau Wi-Fi** :
Remplacer par l'IP locale de votre machine :
```java
private static final String BASE_URL = "http://192.168.1.XXX:8080/";
```

**Pour un serveur distant** :
```java
private static final String BASE_URL = "https://votre-serveur.com/";
```

### 4.4 Synchroniser Gradle
Android Studio → File → Sync Project with Gradle Files

### 4.5 Lancer l'application
1. S'assurer que le backend Spring Boot est en cours d'exécution
2. S'assurer que MySQL est démarré
3. Sélectionner un émulateur ou un appareil physique
4. Cliquer Run (triangle vert)

---

## Étape 5 : Test de l'application

### Scénario 1 : Inscription et connexion client
1. Lancer l'app → SplashScreen → LoginActivity
2. Cliquer "Create Account"
3. Remplir le formulaire d'inscription
4. Se connecter avec les identifiants créés
5. Vérifier la redirection vers HomeClientActivity

### Scénario 2 : Passage d'une commande
1. Se connecter en tant que client
2. Parcourir les catégories
3. Sélectionner des produits, ajouter au panier
4. Ouvrir le panier, vérifier les quantités
5. Valider → Checkout
6. Choisir "Livraison", saisir l'adresse
7. Confirmer la commande
8. Vérifier dans "Mes Commandes"

### Scénario 3 : Administration
1. Se connecter avec `admin@fastfood.com`
2. Vérifier le Dashboard (statistiques)
3. Gérer les produits (ajouter, modifier, supprimer)
4. Consulter les commandes
5. Changer le statut d'une commande (EN_PREPARATION → PRETE → LIVREE)
6. Consulter les ventes
7. Vérifier les stocks

### Scénario 4 : Annulation
1. Client : passer une commande
2. Client : annuler la commande (depuis "Mes Commandes")
3. Vérifier que le stock est restauré

---

## Résolution des problèmes courants

| Problème | Solution |
|----------|----------|
| `Connection refused` sur l'API | Vérifier que le backend Spring Boot est lancé sur le port 8080 |
| `Unable to resolve host` | Vérifier l'URL dans ApiClient.java (10.0.2.2 pour émulateur) |
| Erreur Firebase Auth | Vérifier que google-services.json est à jour et que Email/Password est activé |
| `Table doesn't exist` | Exécuter le script SQL complet dans MySQL |
| Images non chargées | Vérifier que Firebase Storage est activé et les URLs sont correctes |
| `CLEARTEXT communication not permitted` | Vérifier que le Manifest contient `android:usesCleartextTraffic="true"` |

---

## Structure du projet

```
FastFoodApp/
├── database/
│   └── fastfood_db.sql          # Script SQL complet
├── backend/
│   ├── pom.xml                   # Dépendances Maven
│   └── src/main/
│       ├── java/com/fastfood/api/
│       │   ├── entity/           # 6 entités JPA
│       │   ├── repository/       # 6 repositories
│       │   ├── service/          # 5 services
│       │   ├── controller/       # 5 contrôleurs REST
│       │   ├── dto/              # 3 DTOs
│       │   └── config/           # CORS + Exception Handler
│       └── resources/
│           └── application.properties
├── android/
│   └── app/src/main/
│       ├── java/com/fastfood/app/
│       │   ├── activities/       # 19 activités
│       │   ├── adapters/         # 9 adaptateurs
│       │   ├── models/           # 10 modèles
│       │   ├── network/          # Retrofit (ApiClient + ApiService)
│       │   └── utils/            # CartManager, SessionManager, Constants
│       └── res/
│           ├── layout/           # 28 layouts XML
│           ├── drawable/         # Boutons, cartes, badges
│           ├── values/           # Couleurs, strings, thèmes
│           └── menu/             # Navigation bottom
└── docs/
    ├── conception.html           # Document de conception (UML, Merise)
    └── guide-configuration.md    # Ce fichier
```
