# Plan de Tests - FastFood App

## 1. Tests Unitaires Backend (JUnit 5 + Mockito)

### 1.1 ClientServiceTest
| # | Test | Description | Resultat attendu |
|---|------|-------------|------------------|
| 1 | testGetAllClients | Recuperer tous les clients | Liste non vide retournee |
| 2 | testGetClientById_Found | Chercher un client existant | Client retourne |
| 3 | testGetClientById_NotFound | Chercher un client inexistant | RuntimeException lancee |
| 4 | testGetClientByFirebaseUid_Found | Chercher par UID Firebase | Client retourne |
| 5 | testCreateClient_Success | Creer un nouveau client | Client sauvegarde |
| 6 | testCreateClient_EmailExists | Email deja utilise | RuntimeException lancee |
| 7 | testUpdateClient_Success | Modifier un client | Champs mis a jour |

### 1.2 CategorieServiceTest
| # | Test | Description | Resultat attendu |
|---|------|-------------|------------------|
| 1 | testGetAllCategories | Lister les categories | Liste retournee |
| 2 | testGetCategorieById_Found | Categorie existante | Categorie retournee |
| 3 | testGetCategorieById_NotFound | Categorie inexistante | RuntimeException lancee |
| 4 | testCreateCategorie | Creer une categorie | Categorie sauvegardee |
| 5 | testUpdateCategorie | Modifier une categorie | Champs mis a jour |
| 6 | testDeleteCategorie | Supprimer une categorie | delete() appele |

### 1.3 ProduitServiceTest
| # | Test | Description | Resultat attendu |
|---|------|-------------|------------------|
| 1 | testGetAllProduits | Lister tous les produits | Liste complete |
| 2 | testGetProduitsDisponibles | Produits disponibles uniquement | Filtre disponibilite=true |
| 3 | testGetProduitById_Found | Produit existant | Produit retourne |
| 4 | testGetProduitById_NotFound | Produit inexistant | RuntimeException lancee |
| 5 | testCreateProduit_Success | Creer avec categorie valide | Produit avec categorie |
| 6 | testCreateProduit_CategorieNotFound | Categorie inexistante | RuntimeException lancee |
| 7 | testUpdateProduit_Success | Modifier un produit | Champs mis a jour |
| 8 | testDeleteProduit | Supprimer un produit | delete() appele |
| 9 | testUpdateStock_Success | Mettre a jour le stock | Nouvelle quantite |
| 10 | testUpdateStock_NegativeQuantity | Stock negatif | RuntimeException lancee |
| 11 | testGetProduitsStockFaible | Produits sous le seuil | Liste filtree |

### 1.4 AchatServiceTest (Machine a etats des commandes)
| # | Test | Description | Resultat attendu |
|---|------|-------------|------------------|
| 1 | testCreerCommande_Success | Commande avec 2 produits | Stock decremente, total calcule |
| 2 | testCreerCommande_ClientNotFound | Client inexistant | RuntimeException lancee |
| 3 | testCreerCommande_ProduitNotDisponible | Produit indisponible | RuntimeException lancee |
| 4 | testCreerCommande_StockInsuffisant | Stock < quantite demandee | RuntimeException lancee |
| 5 | testCreerCommande_LivraisonSansAdresse | Livraison sans adresse | RuntimeException lancee |
| 6 | testChangerStatut_EnPreparationToPrete | EN_PREPARATION → PRETE | Transition valide |
| 7 | testChangerStatut_PreteToLivree | PRETE → LIVREE | Vente creee automatiquement |
| 8 | testChangerStatut_EnPreparationToAnnulee | EN_PREPARATION → ANNULEE | Stock restaure |
| 9 | testChangerStatut_LivreeToAnnulee | LIVREE → ANNULEE | RuntimeException (interdit) |
| 10 | testChangerStatut_AnnuleeToAny | ANNULEE → tout statut | RuntimeException (interdit) |
| 11 | testChangerStatut_InvalidStatut | Statut invalide | RuntimeException lancee |
| 12 | testAnnulerCommandeClient_Success | Client annule sa commande | Stock restaure |
| 13 | testAnnulerCommandeClient_WrongClient | Annuler commande d'un autre | RuntimeException lancee |
| 14 | testAnnulerCommandeClient_NotEnPreparation | Commande PRETE | RuntimeException lancee |

### 1.5 VenteServiceTest
| # | Test | Description | Resultat attendu |
|---|------|-------------|------------------|
| 1 | testGetAllVentes | Lister les ventes | Liste triee par date |
| 2 | testGetVenteById_Found | Vente existante | Vente retournee |
| 3 | testGetVenteById_NotFound | Vente inexistante | RuntimeException lancee |
| 4 | testConfirmerPaiement_Success | Confirmer paiement | Statut = PAYE |
| 5 | testConfirmerPaiement_DejaPayee | Deja payee | RuntimeException lancee |
| 6 | testGetStatistiques | Dashboard statistiques | Tous les champs remplis |
| 7 | testGetChiffreAffairesParPeriode | CA sur une periode | Montant correct |

---

## 2. Tests d'Integration (MockMvc)

### 2.1 AchatControllerTest
| # | Test | Methode HTTP | Endpoint | Resultat attendu |
|---|------|-------------|----------|------------------|
| 1 | testGetAllAchats | GET | /api/achats | 200 + JSON array |
| 2 | testGetAchatById | GET | /api/achats/1 | 200 + JSON objet |
| 3 | testCreerCommande | POST | /api/achats | 201 Created |
| 4 | testChangerStatut | PUT | /api/achats/1/statut | 200 + statut modifie |
| 5 | testAnnulerCommande | PUT | /api/achats/1/annuler | 200 + statut ANNULEE |

---

## 3. Tests Fonctionnels Android (Manuels)

### 3.1 Authentification
| # | Scenario | Etapes | Resultat attendu |
|---|----------|--------|------------------|
| 1 | Inscription | Remplir formulaire → Valider | Compte cree, redirection login |
| 2 | Connexion client | Email/mdp valides | Redirection HomeClient |
| 3 | Connexion admin | admin@fastfood.com | Redirection AdminDashboard |
| 4 | Deconnexion | Menu → Deconnexion | Retour ecran login |
| 5 | Mot de passe incorrect | Mauvais mdp | Message d'erreur |

### 3.2 Espace Client - Navigation
| # | Scenario | Etapes | Resultat attendu |
|---|----------|--------|------------------|
| 1 | Voir categories | HomeClient → Liste | 5 categories affichees |
| 2 | Voir produits par categorie | Cliquer categorie | Produits filtres |
| 3 | Rechercher un produit | Barre de recherche → "Burger" | Resultats filtres |
| 4 | Detail produit | Cliquer produit | Nom, prix, description, image |

### 3.3 Espace Client - Panier et Commande
| # | Scenario | Etapes | Resultat attendu |
|---|----------|--------|------------------|
| 1 | Ajouter au panier | Detail → "Ajouter" | Badge panier +1 |
| 2 | Modifier quantite | Panier → +/- | Total recalcule |
| 3 | Supprimer du panier | Panier → Supprimer | Article retire |
| 4 | Commander (retrait) | Checkout → Retrait → Confirmer | Commande creee |
| 5 | Commander (livraison) | Checkout → Livraison + adresse | Commande creee |
| 6 | Voir mes commandes | Menu → Mes Commandes | Liste chronologique |
| 7 | Annuler commande | Commande EN_PREPARATION → Annuler | Statut ANNULEE |
| 8 | Annuler impossible | Commande PRETE → Annuler | Message d'erreur |

### 3.4 Espace Administrateur
| # | Scenario | Etapes | Resultat attendu |
|---|----------|--------|------------------|
| 1 | Dashboard | Connexion admin | Statistiques affichees |
| 2 | Ajouter produit | Gestion produits → + | Formulaire, sauvegarde |
| 3 | Modifier produit | Cliquer produit → Modifier | Champs pre-remplis |
| 4 | Supprimer produit | Cliquer → Supprimer | Confirmation + suppression |
| 5 | Voir commandes | Menu → Commandes | Toutes les commandes |
| 6 | Changer statut | Commande → PRETE | Statut mis a jour |
| 7 | Livrer commande | Commande PRETE → LIVREE | Vente creee automatiquement |
| 8 | Gerer stocks | Menu → Stocks | Produits sous seuil en rouge |
| 9 | Modifier stock | Produit → Nouvelle quantite | Stock mis a jour |
| 10 | Consulter ventes | Menu → Ventes | Liste avec montants |
| 11 | Consulter clients | Menu → Clients | Liste des clients inscrits |

---

## 4. Matrice de Couverture des Tests

### Couche Backend
| Composant | Tests Unitaires | Tests Integration | Couverture |
|-----------|:--------------:|:-----------------:|:----------:|
| ClientService | 7 tests | - | Elevee |
| CategorieService | 6 tests | - | Elevee |
| ProduitService | 11 tests | - | Elevee |
| AchatService | 14 tests | - | Tres elevee |
| VenteService | 7 tests | - | Elevee |
| AchatController | - | 5 tests | Moyenne |
| **Total** | **45 tests** | **5 tests** | |

### Couche Android (tests manuels)
| Module | Scenarios | Couverture |
|--------|:---------:|:----------:|
| Authentification | 5 | Elevee |
| Navigation/Catalogue | 4 | Elevee |
| Panier/Commande | 8 | Tres elevee |
| Administration | 11 | Tres elevee |
| **Total** | **28 scenarios** | |

---

## 5. Technologies de Test Utilisees

| Technologie | Role | Version |
|-------------|------|---------|
| JUnit 5 | Framework de test Java | 5.10.x |
| Mockito | Mocking des dependances | 5.x |
| Spring Boot Test | Tests d'integration Spring | 3.2.5 |
| MockMvc | Simulation des requetes HTTP | (inclus) |
| H2 Database | Base de donnees en memoire pour tests | 2.x |
| AssertJ | Assertions fluides | (inclus) |

---

## 6. Comment Lancer les Tests

```bash
# Depuis le dossier backend/
cd backend

# Lancer tous les tests
mvn test

# Lancer un test specifique
mvn test -Dtest=AchatServiceTest

# Lancer les tests avec rapport detaille
mvn test -Dsurefire.reportFormat=plain
```
