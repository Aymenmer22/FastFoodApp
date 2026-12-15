import html
screens=[
("Espace client",[
("01_splash","Écran de démarrage","Logo FastFood affiché 2 s, puis redirection : session ouverte → accueil (client ou admin), sinon → connexion."),
("02_connexion","Connexion","Email + mot de passe vérifiés par Firebase Auth, puis le profil est chargé depuis MySQL via l'API (créé automatiquement s'il manque)."),
("03_inscription","Inscription","Création du compte Firebase puis du profil client (nom, prénom, téléphone, adresse) dans MySQL."),
("04_accueil","Accueil client","Catégories (Hamburgers, Pizzas, Sandwichs, Tacos, Boissons) et produits mis en avant, barre de recherche."),
("05_produits","Liste des produits","Produits d'une catégorie avec photo, prix et disponibilité ; recherche par nom."),
("06_detail_produit","Détail d'un produit","Photo, description, prix, stock ; choix de la quantité et ajout au panier."),
("07_panier","Panier","Lignes de commande, modification des quantités, total calculé en direct."),
("08_validation","Validation de la commande","Choix livraison ou retrait, adresse, mode de paiement ; envoi de la commande à l'API (le stock est décrémenté)."),
("09_mes_commandes","Mes commandes","Historique du client avec statut coloré : en préparation, prête, livrée, annulée."),
("10_detail_commande","Détail d'une commande","Produits, quantités, montant, statut ; annulation possible tant que la commande n'est pas livrée."),
("11_profil","Profil","Informations du client, modification et déconnexion."),
]),
("Espace administrateur",[
("12_dashboard_admin","Tableau de bord","Statistiques : commandes, en préparation, chiffre d'affaires, clients, produits, stock faible ; accès à chaque module."),
("13_gerer_produits","Gestion des produits","Liste complète, ajout, modification, suppression."),
("14_ajout_produit","Ajout / modification d'un produit","Nom, description, prix, stock, catégorie, disponibilité et photo (Firebase Storage)."),
("15_gerer_stock","Gestion du stock","Quantités en stock et alerte sur les produits à stock faible, mise à jour rapide."),
("16_gerer_commandes","Gestion des commandes","Toutes les commandes, filtrées par statut."),
("17_detail_commande_admin","Détail d'une commande (admin)","Contenu de la commande et changement de statut : en préparation → prête → livrée (ou annulée)."),
("18_gerer_ventes","Gestion des ventes","Ventes créées automatiquement à la livraison, suivi du paiement et du chiffre d'affaires."),
("19_gerer_clients","Gestion des clients","Liste des clients inscrits et nombre total."),
]),
]
def fig(n,t,d,i):
    return f'''<figure><div class="ph"><img src="captures/{n}.png" onerror="this.parentNode.classList.add('empty');this.remove()"><span>Capture à insérer<br><small>captures/{n}.png</small></span></div>
<figcaption><b>Figure {i} — {html.escape(t)}</b><br>{html.escape(d)}</figcaption></figure>'''
body=[];i=1
for sec,items in screens:
    body.append(f'<h2 class="pb">{sec}</h2><div class="grid">')
    for n,t,d in items:
        body.append(fig(n,t,d,i)); i+=1
    body.append('</div>')
ep=[("Clients","GET /api/clients · GET /api/clients/{id} · GET /api/clients/firebase/{uid} · POST · PUT /{id} · DELETE /{id} · GET /{id}/commandes"),
("Produits","GET /api/produits · /disponibles · /{id} · /categorie/{id} · /recherche · /stock-faible · POST · PUT /{id} · PUT /{id}/stock · DELETE /{id}"),
("Catégories","GET /api/categories · /{id} · /{id}/produits · POST · PUT /{id} · DELETE /{id}"),
("Commandes (achats)","GET /api/achats · /{id} · /{id}/details · /statut/{statut} · /client/{id} · POST · PUT /{id}/statut · PUT /{id}/annuler"),
("Ventes","GET /api/ventes · /{id} · /periode · /statistiques · /chiffre-affaires · PUT /{id}/paiement")]
eprows="".join(f"<tr><td><b>{a}</b></td><td>{html.escape(b)}</td></tr>" for a,b in ep)
doc=f'''<!DOCTYPE html><html lang="fr"><head><meta charset="utf-8"><title>Rapport FastFood App</title><style>
@page{{size:A4;margin:16mm}}
body{{font-family:Segoe UI,Arial,sans-serif;color:#2C3E50;font-size:11pt;line-height:1.45}}
h1{{color:#E84C3D;font-size:30pt;margin:0}} h2{{color:#E84C3D;border-bottom:2px solid #E84C3D;padding-bottom:4px;margin-top:26px}} h3{{margin-bottom:4px}}
.pb{{break-before:page}} .cover{{text-align:center;padding-top:90mm}} .cover p{{color:#7F8C8D;font-size:14pt}}
table{{border-collapse:collapse;width:100%;font-size:10pt}} td,th{{border:1px solid #ddd;padding:5px 8px;vertical-align:top}} th{{background:#E84C3D;color:#fff;text-align:left}}
.grid{{display:grid;grid-template-columns:repeat(3,1fr);gap:14px}} figure{{margin:0;break-inside:avoid}}
.ph{{border:1px solid #ccc;border-radius:10px;overflow:hidden;background:#fafafa}} .ph img{{width:100%;display:block}}
.ph.empty{{height:78mm;display:flex;align-items:center;justify-content:center;border:2px dashed #E84C3D;color:#E84C3D;text-align:center}} .ph:not(.empty) span{{display:none}}
figcaption{{font-size:8.5pt;margin-top:4px}} .box{{background:#FDEDEB;border-left:4px solid #E84C3D;padding:8px 12px}}
code{{background:#f2f2f2;padding:1px 4px;border-radius:3px}}
</style></head><body>
<div class="cover"><h1>FastFood App</h1><p>Application mobile de commande de restauration rapide<br>Android · Spring Boot · MySQL · Firebase</p><p style="margin-top:40mm">Rapport de projet universitaire</p></div>

<h2 class="pb">1. Présentation du projet</h2>
<p>FastFood App permet à des clients de consulter un catalogue de produits (hamburgers, pizzas, sandwichs, tacos, boissons), de composer un panier et de passer commande en livraison ou en retrait. Un espace administrateur permet de gérer les produits, le stock, les commandes, les ventes et les clients.</p>
<h3>Fonctionnalités</h3>
<table><tr><th>Espace client</th><th>Espace administrateur</th></tr>
<tr><td>Inscription et connexion (Firebase)<br>Catalogue par catégorie, recherche<br>Panier et validation de commande<br>Suivi et annulation des commandes<br>Profil</td>
<td>Tableau de bord et statistiques<br>CRUD produits avec photo<br>Gestion du stock et alertes<br>Traitement des commandes par statut<br>Suivi des ventes et du chiffre d'affaires<br>Liste des clients</td></tr></table>

<h2>2. Architecture</h2>
<p>Application Android (Java, XML) → requêtes REST JSON (Retrofit) → API Spring Boot 3 (JPA, validation) → base MySQL. L'authentification est assurée par Firebase Auth ; le profil MySQL est relié au compte par le champ <code>firebase_uid</code>. Les photos peuvent être stockées sur Firebase Storage ou référencées par URL.</p>
<table><tr><th>Couche</th><th>Technologies</th></tr>
<tr><td>Application mobile</td><td>Java, XML, Retrofit 2, Gson, Glide, Material Components, Firebase Auth/Storage</td></tr>
<tr><td>API</td><td>Spring Boot 3.2, Spring Data JPA, Bean Validation, Lombok</td></tr>
<tr><td>Base de données</td><td>MySQL (6 tables)</td></tr>
<tr><td>Tests</td><td>JUnit 5, Mockito, MockMvc, H2 : 52 tests automatisés</td></tr></table>

<h2>3. Base de données</h2>
<table><tr><th>Table</th><th>Rôle</th></tr>
<tr><td>categorie</td><td>Catégories de produits</td></tr><tr><td>produit</td><td>Catalogue, prix, stock, photo, disponibilité (FK catégorie)</td></tr>
<tr><td>client</td><td>Clients inscrits, <code>firebase_uid</code> unique</td></tr><tr><td>achat</td><td>Commandes : mode de réception, statut, montant (FK client)</td></tr>
<tr><td>detail_achat</td><td>Lignes de commande avec prix figé (FK achat, produit)</td></tr><tr><td>vente</td><td>Vente créée à la livraison, statut de paiement (FK achat unique)</td></tr></table>
<h3>Cycle de vie d'une commande</h3>
<p class="box"><b>EN_PREPARATION → PRETE → LIVREE</b>, avec annulation (<b>ANNULEE</b>) possible avant la livraison. Le stock est décrémenté à la commande et restitué à l'annulation ; une vente est créée automatiquement à la livraison.</p>

<h2>4. API REST</h2><table><tr><th>Ressource</th><th>Endpoints</th></tr>{eprows}</table>
<p>Les erreurs métier renvoient un code HTTP 400 avec un message JSON explicite.</p>

<h2>5. Tests</h2>
<p>52 tests automatisés : services (clients, catégories, produits, commandes, ventes) et contrôleur des commandes (MockMvc, base H2). Le plan de tests complet est dans <code>docs/plan-de-tests.md</code>.</p>

<h1 class="pb" style="font-size:20pt;border:0;margin-top:0;color:#E84C3D">6. Captures d'écran de l'application</h1>
{"".join(body)}

<h2 class="pb">7. Conclusion et perspectives</h2>
<p>Le projet couvre la conception (UML, Merise), la base de données, l'API, l'application Android, l'intégration et les tests. Pistes d'amélioration : sécuriser l'API (authentification des requêtes, HTTPS), héberger le backend en ligne, notifications de changement de statut, paiement en ligne.</p>
</body></html>'''
open('rapport.html','w',encoding='utf-8').write(doc)
