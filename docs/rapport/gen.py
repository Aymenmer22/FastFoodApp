import html
E=html.escape

def code(s): return '<pre>'+E(s.strip('\n'))+'</pre>'
def shot(files,title,text,cols=None):
    imgs=''.join(f'<div class="ph"><img src="captures/{f}.jpg"></div>' for f in files)
    return f'<div class="shotrow"><div class="shots n{len(files)}">{imgs}</div><div class="shottxt"><h4>{title}</h4>{text}</div></div>'

# ---------- SVG ----------
def box(x,y,w,h,t,fill='#fff',stroke='#E84C3D',tc='#2C3E50',fs=13,bold=True,top=False):
    ty=y+22 if top else y+h/2+4
    return f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="8" fill="{fill}" stroke="{stroke}" stroke-width="2"/><text x="{x+w/2}" y="{ty}" text-anchor="middle" font-size="{fs}" fill="{tc}" font-weight="{"700" if bold else "400"}">{t}</text>'
def arrow(x1,y1,x2,y2,label='',dash=False,dy=-6,anchor='middle'):
    d=' stroke-dasharray="5,4"' if dash else ''
    lx,ly=(x1+x2)/2,(y1+y2)/2+dy
    return f'<line x1="{x1}" y1="{y1}" x2="{x2}" y2="{y2}" stroke="#2C3E50" stroke-width="1.8"{d} marker-end="url(#ar)"/>'+(f'<text x="{lx}" y="{ly}" text-anchor="{anchor}" font-size="11" fill="#555">{label}</text>' if label else '')
DEFS='<defs><marker id="ar" markerWidth="10" markerHeight="8" refX="9" refY="4" orient="auto"><path d="M0,0 L10,4 L0,8 z" fill="#2C3E50"/></marker></defs>'
def svg(w,h,body): return f'<svg viewBox="0 0 {w} {h}" width="100%" font-family="Segoe UI,Arial,sans-serif">{DEFS}{body}</svg>'

archi=svg(720,330,
 box(20,100,170,110,'Application Android','#FDEDEB',top=True)+
 '<text x="105" y="150" text-anchor="middle" font-size="11" fill="#555">Java + XML</text><text x="105" y="170" text-anchor="middle" font-size="11" fill="#555">Retrofit · Gson · Glide</text>'+
 box(270,60,200,190,'API REST Spring Boot','#FFF7F6',top=True)+
 box(290,100,160,34,'Controller (HTTP/JSON)',fs=11)+box(290,148,160,34,'Service (regles metier)',fs=11)+box(290,196,160,34,'Repository (JPA)',fs=11)+
 '<line x1="370" y1="134" x2="370" y2="148" stroke="#2C3E50" marker-end="url(#ar)"/><line x1="370" y1="182" x2="370" y2="196" stroke="#2C3E50" marker-end="url(#ar)"/>'+
 box(550,100,150,110,'MySQL','#EAF4FB','#2E86C1',top=True)+
 '<text x="625" y="150" text-anchor="middle" font-size="11" fill="#555">fastfood_db</text><text x="625" y="170" text-anchor="middle" font-size="11" fill="#555">6 tables</text>'+
 arrow(190,150,270,150,'HTTP / JSON',dy=-8)+arrow(470,150,550,150,'JPA / JDBC',dy=-8)+
 box(200,275,320,42,'Firebase Auth + Storage (Google)','#FFF4E0','#F39C12',fs=12)+
 arrow(105,210,230,275,'connexion, photos',dash=True,dy=18,anchor='start')+
 '<text x="360" y="30" text-anchor="middle" font-size="14" fill="#2C3E50" font-weight="700">Architecture 3 couches</text>')

def table(x,y,w,title,rows):
    h=22+16*len(rows)
    s=f'<rect x="{x}" y="{y}" width="{w}" height="{h}" fill="#fff" stroke="#2C3E50" stroke-width="1.5"/><rect x="{x}" y="{y}" width="{w}" height="22" fill="#E84C3D"/><text x="{x+8}" y="{y+15}" font-size="12" font-weight="700" fill="#fff">{title}</text>'
    for i,r in enumerate(rows):
        ty=y+22+16*i+12
        col='#C0392B' if ('PK' in r) else ('#2E86C1' if 'FK' in r else '#2C3E50')
        s+=f'<text x="{x+8}" y="{ty}" font-size="10.5" fill="{col}">{E(r)}</text>'
    return s
def line(d,label='',lx=0,ly=0):
    return f'<path d="{d}" fill="none" stroke="#2C3E50" stroke-width="1.6"/>'+(f'<text x="{lx}" y="{ly}" font-size="11" font-weight="700" fill="#E84C3D">{label}</text>' if label else '')
erd=svg(740,440,
 table(20,20,170,'categorie',['PK id_categorie','nom_categorie','description','image_url','date_creation'])+
 table(270,20,190,'produit',['PK id_produit','nom_produit','description','prix','image_url','quantite_stock','FK id_categorie','disponibilite','date_creation','date_modification'])+
 table(20,260,190,'client',['PK id_client','nom','prenom','email  (unique)','telephone','firebase_uid  (unique)','adresse','date_inscription'])+
 table(270,270,190,'achat',['PK id_achat','FK id_client','date_achat','montant_total','mode_reception','adresse_livraison','statut','mode_paiement'])+
 table(520,110,190,'detail_achat',['PK id_detail','FK id_achat','FK id_produit','quantite','prix_unitaire','sous_total'])+
 table(520,290,190,'vente',['PK id_vente','FK id_achat  (unique)','date_vente','montant_total','statut_paiement'])+
 line('M190,70 H270')+'<text x="194" y="64" font-size="11" font-weight="700" fill="#E84C3D">1</text><text x="255" y="64" font-size="11" font-weight="700" fill="#E84C3D">N</text>'+
 line('M210,330 H270')+'<text x="214" y="324" font-size="11" font-weight="700" fill="#E84C3D">1</text><text x="255" y="324" font-size="11" font-weight="700" fill="#E84C3D">N</text>'+
 line('M460,150 H520')+'<text x="464" y="144" font-size="11" font-weight="700" fill="#E84C3D">1</text><text x="505" y="144" font-size="11" font-weight="700" fill="#E84C3D">N</text>'+
 line('M615,228 V250 H365 V270')+'<text x="622" y="244" font-size="11" font-weight="700" fill="#E84C3D">N</text><text x="372" y="266" font-size="11" font-weight="700" fill="#E84C3D">1</text>'+
 line('M460,345 H520')+'<text x="464" y="339" font-size="11" font-weight="700" fill="#E84C3D">1</text><text x="505" y="339" font-size="11" font-weight="700" fill="#E84C3D">1</text>')

state=svg(720,230,
 box(10,40,170,50,'EN_PREPARATION','#EAF4FB','#2E86C1')+box(275,40,150,50,'PRETE','#FEF5E7','#F39C12')+box(530,40,160,50,'LIVREE','#E9F7EF','#27AE60')+box(275,150,150,50,'ANNULEE','#FDEDEC','#C0392B')+
 arrow(180,65,275,65,'prete')+arrow(425,65,530,65,'livree')+
 arrow(120,90,300,150,'annulation',dy=-2,anchor='middle')+arrow(350,90,350,150,'annulation',dy=0,anchor='start')+
 '<text x="610" y="130" text-anchor="middle" font-size="11" fill="#555">Etat final : une vente est</text><text x="610" y="146" text-anchor="middle" font-size="11" fill="#555">creee automatiquement</text>'+
 '<text x="570" y="200" text-anchor="middle" font-size="11" fill="#555">Aucune transition depuis LIVREE / ANNULEE</text>')

def msg(x1,x2,y,t): 
    return arrow(x1,y,x2,y,'',dy=0)+f'<text x="{(x1+x2)/2}" y="{y-6}" text-anchor="middle" font-size="10.5" fill="#2C3E50">{E(t)}</text>'
seq=svg(720,330,
 ''.join(f'<rect x="{x-60}" y="10" width="120" height="28" rx="6" fill="#E84C3D"/><text x="{x}" y="29" text-anchor="middle" font-size="12" fill="#fff" font-weight="700">{t}</text><line x1="{x}" y1="38" x2="{x}" y2="320" stroke="#999" stroke-dasharray="4,4"/>' for x,t in [(90,'App Android'),(360,'API Spring Boot'),(620,'MySQL')])+
 msg(90,360,70,'1. POST /api/achats (client, mode, adresse, produits)')+
 msg(360,620,105,'2. Le client existe ?')+
 msg(360,620,140,'3. Chaque produit : dispo + stock suffisant ?')+
 msg(360,620,175,'4. INSERT achat + detail_achat, stock - quantite')+
 msg(620,360,210,'5. OK (transaction validee)')+
 msg(360,90,245,'6. Commande creee (EN_PREPARATION, total)')+
 '<text x="90" y="285" font-size="10.5" fill="#2C3E50">7. Panier vide + ecran Mes commandes</text>'+
 '<text x="360" y="310" text-anchor="middle" font-size="10.5" fill="#C0392B">Si erreur (stock, produit indisponible...) : rollback + HTTP 400 + message</text>')

# ---------- contenu ----------
P1=[]
P1.append('<h2>1. Presentation de l\'application</h2><p>FastFood est une application Android de commande de restauration rapide. Le <b>client</b> parcourt le menu (hamburgers, pizzas, sandwichs, tacos, boissons), remplit son panier et passe commande en <b>livraison</b> ou en <b>retrait</b> au restaurant, avec paiement a la reception. L\'<b>administrateur</b> (le vendeur) suit l\'activite : stock, commandes, ventes, clients.</p>')
P1.append('<table><tr><th>Espace client</th><th>Espace administrateur</th></tr><tr><td>Inscription / connexion<br>Menu par categories, recherche<br>Panier, validation de commande<br>Suivi et annulation des commandes<br>Profil</td><td>Tableau de bord (statistiques)<br>Gestion des produits et du stock<br>Traitement des commandes par statut<br>Suivi des ventes<br>Liste des clients</td></tr></table><p>Le role est determine a la connexion : le compte <code>admin@fastfood.com</code> ouvre l\'espace administrateur, tous les autres comptes ouvrent l\'espace client.</p>')
P1.append('<h2>2. Parcours du client</h2>')
P1.append(shot(['login'],'2.1 Connexion','<p>Ecran d\'accueil de l\'application. L\'utilisateur saisit son email et son mot de passe, verifies par <b>Firebase Authentication</b>. Un nouveau client utilise « Creer un compte ». Au lancement, si une session est deja ouverte, l\'app saute cet ecran.</p><p class="note">Apres la connexion, l\'application recupere le profil du client dans la base MySQL (par son identifiant Firebase).</p>'))
P1.append(shot(['accueil','recherche'],'2.2 Accueil : categories et menu','<p>L\'accueil affiche une <b>barre de recherche</b>, les <b>categories</b> (defilement horizontal) et le <b>menu populaire</b> avec photo, description et prix. Un appui sur une categorie liste ses produits ; un appui sur un produit ouvre sa fiche (quantite, ajout au panier).</p><p>La capture de droite montre la recherche : en touchant la barre, le clavier apparait et la liste se filtre par nom.</p><p class="note">La barre du bas (Accueil, Commandes, Panier, Profil) permet de naviguer entre les ecrans principaux.</p>'))
P1.append(shot(['panier'],'2.3 Panier','<p>Chaque ligne montre la photo, le prix unitaire et la quantite, modifiable avec les boutons <b>−</b> et <b>+</b> (a 0, la ligne disparait). Le bandeau rouge affiche le sous-total, la livraison et le total. Le panier est <b>memorise dans le telephone</b> : il survit a la fermeture de l\'application.</p>'))
P1.append(shot(['validation_retrait','validation_livraison'],'2.4 Validation de la commande','<p>Le client choisit le <b>mode de reception</b> :</p><ul><li><b>Retrait au restaurant</b> (gauche) : aucune adresse necessaire ;</li><li><b>Livraison a domicile</b> (droite) : un champ <i>Adresse de livraison</i> apparait et devient obligatoire.</li></ul><p>Le recapitulatif indique le nombre d\'articles et le total. Le paiement se fait <b>a la reception</b>. « Confirmer la commande » envoie la commande au serveur, qui verifie le stock.</p>'))
P1.append(shot(['mes_commandes'],'2.5 Mes commandes','<p>Apres confirmation, un message « Commande confirmee ! » s\'affiche et l\'historique s\'ouvre. Chaque commande indique son numero, sa date, le nombre d\'articles, le montant et son <b>statut colore</b> (ici « En preparation »). Le client peut ouvrir la commande pour voir le detail et l\'annuler tant qu\'elle est <i>en preparation</i>.</p>'))
P1.append(shot(['profil'],'2.6 Profil','<p>Le profil rappelle le nom, l\'email, le telephone, l\'adresse et la date d\'inscription. « Modifier le profil » met a jour les informations dans la base ; « Deconnexion » ferme la session Firebase et vide la session locale.</p>'))
P1.append('<h2 class="pb">3. Espace administrateur</h2>')
P1.append(shot(['dashboard'],'3.1 Tableau de bord','<p>Six indicateurs en temps reel, calcules par l\'API : nombre de <b>commandes</b>, commandes <b>en preparation</b>, <b>chiffre d\'affaires</b>, nombre de <b>clients</b>, de <b>produits</b> et de produits a <b>stock faible</b> (moins de 5 unites). Sous « Gestion », quatre acces : produits, commandes, clients, ventes. La barre du bas donne un acces direct aux modules.</p><p class="note">Le chiffre d\'affaires du tableau de bord ne compte que les ventes <b>payees</b> (38 520 DA ici), alors que l\'ecran Ventes totalise toutes les ventes, payees ou en attente (42 380 DA).</p>'))
P1.append(shot(['produits_admin'],'3.2 Gestion des produits','<p>La liste montre pour chaque produit la photo, la categorie, le prix et le <b>stock</b> (badge vert, rouge sous le seuil d\'alerte). Le crayon modifie le produit, la corbeille le supprime, et le bouton rond <b>+</b> en bas a droite ajoute un produit (nom, description, prix, stock, categorie, disponibilite, photo).</p>'))
P1.append(shot(['commandes_admin'],'3.3 Gestion des commandes','<p>Toutes les commandes, les plus recentes d\'abord, avec le client, la date, le mode (livraison ou retrait) et le montant. Les onglets <b>Toutes / En preparation / Pretes / Livrees</b> filtrent par statut. Un appui ouvre le detail pour faire avancer la commande : <i>en preparation → prete → livree</i>, ou l\'annuler.</p>'))
P1.append(shot(['ventes'],'3.4 Consultation des ventes','<p>Une <b>vente</b> est creee automatiquement quand une commande passe a « Livree ». L\'ecran affiche le <b>nombre de ventes</b>, le <b>chiffre d\'affaires</b> total et la liste : numero de vente, commande associee, date, montant et statut de paiement (<span class="g">Paye</span> / <span class="o">En attente</span>). L\'administrateur marque une vente comme payee a l\'encaissement.</p>'))
P1.append('<h2>4. Cycle de vie d\'une commande</h2>'+state+'<ul><li>A la commande, le <b>stock est decremente</b> ; a l\'annulation, il est <b>restitue</b>.</li><li>Le client ne peut annuler que si la commande est « En preparation ». L\'administrateur peut annuler jusqu\'a « Prete ».</li><li>Une commande livree ou annulee ne peut plus changer de statut.</li></ul>')

P2=[]
P2.append('<h2>5. Architecture generale</h2>'+archi+'<p>L\'application suit une architecture <b>client / serveur</b> en trois couches. L\'application Android ne parle jamais directement a MySQL : elle appelle une <b>API REST</b> qui echange du JSON. Firebase gere uniquement l\'identite (email / mot de passe) et le stockage des photos envoyees par l\'administrateur.</p>')
P2.append('<table><tr><th>Couche</th><th>Technologies</th><th>Role</th></tr><tr><td>Mobile</td><td>Java 8+, XML, Android SDK 34 (minSdk 24), Retrofit 2.9, Gson, Glide 4.16, Material Components</td><td>Interface, navigation, panier local, appels API</td></tr><tr><td>Identite</td><td>Firebase Auth, Firebase Storage</td><td>Comptes utilisateurs, photos des produits</td></tr><tr><td>API</td><td>Spring Boot 3.2, Spring Web, Spring Data JPA (Hibernate), Bean Validation, Lombok</td><td>Regles metier, acces aux donnees</td></tr><tr><td>Donnees</td><td>MySQL (InnoDB, utf8mb4)</td><td>Stockage persistant, integrite</td></tr><tr><td>Tests</td><td>JUnit 5, Mockito, MockMvc, H2</td><td>52 tests automatises</td></tr></table>')
P2.append('<h3>Organisation du depot</h3>'+code('''FastFoodApp/
├── android/                         application mobile
│   └── app/src/main/
│       ├── java/com/fastfood/app/
│       │   ├── activities/          19 ecrans (client/, admin/, Login, Register, Splash)
│       │   ├── adapters/            9 adaptateurs RecyclerView
│       │   ├── models/              objets JSON (Produit, Achat, Client...)
│       │   ├── network/             ApiClient (Retrofit) + ApiService (endpoints)
│       │   └── utils/               SessionManager, CartManager, Constants, DateUtils, ImageUtils
│       └── res/                     28 layouts XML, drawables, images integrees
├── backend/src/main/java/com/fastfood/api/
│   ├── controller/                  5 controleurs REST
│   ├── service/                     5 services (regles metier)
│   ├── repository/                  6 repositories Spring Data JPA
│   ├── entity/                      6 entites JPA
│   ├── dto/                         objets de transfert (AchatRequest, StatistiquesDTO...)
│   └── config/                      CORS, gestion globale des erreurs
├── database/                        fastfood_db.sql, donnees_demo.sql, photos_*.sql
└── docs/                            conception UML/Merise, tests, guides, rapport'''))

P2.append('<h2 class="pb">6. Base de donnees MySQL</h2><p>Le schema a ete conçu en Merise (MCD → MLD → MPD) puis ecrit en SQL (<code>database/fastfood_db.sql</code>). Il comporte <b>6 tables</b> liees par des cles etrangeres.</p>'+erd)
P2.append('<table><tr><th>Table</th><th>Role</th><th>Contraintes importantes</th></tr><tr><td>categorie</td><td>Familles de produits</td><td>—</td></tr><tr><td>produit</td><td>Catalogue</td><td><code>prix &gt; 0</code>, <code>quantite_stock &gt;= 0</code>, FK categorie (RESTRICT)</td></tr><tr><td>client</td><td>Clients inscrits</td><td><code>email</code> et <code>firebase_uid</code> uniques : lien avec le compte Firebase</td></tr><tr><td>achat</td><td>Commande</td><td><code>mode_reception</code> IN (LIVRAISON, RETRAIT) ; <code>statut</code> IN (EN_PREPARATION, PRETE, LIVREE, ANNULEE)</td></tr><tr><td>detail_achat</td><td>Lignes de commande</td><td><code>quantite &gt; 0</code> ; <b>prix fige</b> a la commande ; suppression en cascade avec l\'achat</td></tr><tr><td>vente</td><td>Vente finalisee</td><td><code>id_achat</code> unique : une seule vente par commande ; <code>statut_paiement</code> IN (EN_ATTENTE, PAYE)</td></tr></table>')
P2.append('<p><b>Choix de conception.</b> Le prix est copie dans <code>detail_achat.prix_unitaire</code> : si le prix d\'un produit change plus tard, l\'historique des commandes reste exact. Des index accelerent les recherches frequentes (<code>achat.statut</code>, <code>achat.date_achat</code>, <code>produit.id_categorie</code>...).</p><p><b>Scripts fournis :</b> <code>fastfood_db.sql</code> (schema + donnees de test, relancable), <code>donnees_demo.sql</code> (10 clients, 30 commandes et leurs ventes pour la demonstration), <code>photos_locales.sql</code> (retire les liens d\'images pour utiliser celles de l\'application).</p>')

P2.append('<h2 class="pb">7. Le backend Spring Boot</h2><h3>7.1 Principe des couches</h3><ul><li><b>Controller</b> : recoit la requete HTTP, valide les donnees (<code>@Valid</code>), appelle le service et renvoie du JSON.</li><li><b>Service</b> : contient toutes les regles metier (stock, transitions de statut...). Les methodes sont <code>@Transactional</code> : en cas d\'erreur, tout est annule.</li><li><b>Repository</b> : interfaces Spring Data JPA ; les requetes simples sont deduites du nom de la methode (<code>findByClientIdClientOrderByDateAchatDesc</code>), les autres sont ecrites en JPQL.</li><li><b>Entity</b> : classes annotees <code>@Entity</code> liees aux tables (Lombok genere getters et setters).</li></ul>')
P2.append('<h3>7.2 Exemple d\'entite (Achat)</h3>'+code('''@Entity @Table(name = "achat") @Data
public class Achat {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_achat")
    private Long idAchat;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_client", nullable = false)
    private Client client;

    @Column(name = "montant_total", precision = 10, scale = 2)
    private BigDecimal montantTotal = BigDecimal.ZERO;

    @Column(nullable = false, length = 20)
    private String statut = "EN_PREPARATION";

    @OneToMany(mappedBy = "achat", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<DetailAchat> details = new ArrayList<>();

    @PrePersist
    protected void onCreate() { this.dateAchat = LocalDateTime.now(); }
}'''))
P2.append('<h3>7.3 Regle metier centrale : creer une commande</h3><p>La methode <code>AchatService.creerCommande</code> enchaine, dans une seule transaction : verification du client, controle de l\'adresse pour une livraison, puis pour chaque produit controle de la disponibilite et du stock, creation de la ligne avec le prix fige, decrementation du stock et calcul du total.</p>'+code('''public Achat creerCommande(AchatRequest request) {
    Client client = clientRepository.findById(request.getIdClient())
        .orElseThrow(() -> new RuntimeException("Client non trouve ..."));

    if ("LIVRAISON".equals(request.getModeReception())
            && (request.getAdresseLivraison() == null || request.getAdresseLivraison().isBlank()))
        throw new RuntimeException("L'adresse de livraison est obligatoire pour une livraison");

    Achat achat = new Achat();
    achat.setClient(client);
    achat.setStatut("EN_PREPARATION");
    achat = achatRepository.save(achat);

    BigDecimal montantTotal = BigDecimal.ZERO;
    for (DetailAchatDTO d : request.getDetails()) {
        Produit produit = produitRepository.findById(d.getIdProduit()).orElseThrow(...);
        if (!produit.getDisponibilite())
            throw new RuntimeException("Le produit '" + produit.getNomProduit() + "' n'est pas disponible");
        if (produit.getQuantiteStock() < d.getQuantite())
            throw new RuntimeException("Stock insuffisant pour '" + produit.getNomProduit() + "' ...");

        DetailAchat detail = new DetailAchat();
        detail.setPrixUnitaire(produit.getPrix());                       // prix fige
        detail.setSousTotal(produit.getPrix().multiply(BigDecimal.valueOf(d.getQuantite())));
        detailAchatRepository.save(detail);

        produit.setQuantiteStock(produit.getQuantiteStock() - d.getQuantite()); // stock -
        produitRepository.save(produit);
        montantTotal = montantTotal.add(detail.getSousTotal());
    }
    achat.setMontantTotal(montantTotal);
    return achatRepository.save(achat);
}'''))
P2.append('<h3>7.4 Machine a etats des commandes</h3>'+code('''private void validerTransition(String actuel, String nouveau) {
    boolean ok = switch (actuel) {
        case "EN_PREPARATION" -> "PRETE".equals(nouveau) || "ANNULEE".equals(nouveau);
        case "PRETE"          -> "LIVREE".equals(nouveau) || "ANNULEE".equals(nouveau);
        default               -> false;      // LIVREE et ANNULEE sont des etats finaux
    };
    if (!ok) throw new RuntimeException("Transition de statut non autorisee : " + actuel + " -> " + nouveau);
}
// changerStatut() : ANNULEE -> restaurerStock(achat) ; LIVREE -> creerVenteAutomatique(achat)'''))
P2.append('<h3>7.5 Gestion des erreurs</h3><p>Une classe <code>@RestControllerAdvice</code> transforme toute exception metier en reponse <b>HTTP 400</b> avec un JSON contenant un champ <code>message</code> lisible. L\'application mobile l\'affiche a l\'utilisateur (« Stock insuffisant pour ... »). Les erreurs de validation (<code>@NotBlank</code>, <code>@Email</code>) renvoient le detail champ par champ. La configuration CORS autorise les appels sur <code>/api/**</code>.</p>')
P2.append('<h3>7.6 Les endpoints de l\'API</h3><table><tr><th>Ressource</th><th>Endpoints</th></tr><tr><td>Clients <code>/api/clients</code></td><td>GET liste, GET /{id}, GET /firebase/{uid}, POST, PUT /{id}, DELETE /{id}, GET /{id}/commandes</td></tr><tr><td>Produits <code>/api/produits</code></td><td>GET liste, /disponibles, /{id}, /categorie/{id}, /recherche, /stock-faible ; POST ; PUT /{id} ; PUT /{id}/stock ; DELETE /{id}</td></tr><tr><td>Categories <code>/api/categories</code></td><td>GET liste, /{id}, /{id}/produits ; POST ; PUT /{id} ; DELETE /{id}</td></tr><tr><td>Commandes <code>/api/achats</code></td><td>GET liste, /{id}, /{id}/details, /statut/{s}, /client/{id} ; POST ; PUT /{id}/statut ; PUT /{id}/annuler</td></tr><tr><td>Ventes <code>/api/ventes</code></td><td>GET liste, /{id}, /periode, /statistiques, /chiffre-affaires ; PUT /{id}/paiement</td></tr></table>')
P2.append('<h3>7.7 Configuration</h3>'+code('''server.port=8080                                   # 8081 si le port 8080 est deja pris
spring.datasource.url=jdbc:mysql://localhost:3306/fastfood_db?...
spring.datasource.username=root
spring.datasource.password=...                       # mot de passe MySQL
spring.jpa.hibernate.ddl-auto=validate               # verifie que les entites correspondent aux tables
spring.jackson.serialization.write-dates-as-timestamps=false   # dates au format ISO'''))

P2.append('<h2 class="pb">8. L\'application Android (frontend)</h2><h3>8.1 Structure</h3><p>Chaque ecran est une <b>Activity</b> Java associee a un layout XML. Les listes (produits, commandes, ventes...) utilisent un <b>RecyclerView</b> avec un <b>Adapter</b> qui transforme chaque objet en ligne visuelle. Les objets <b>models</b> refletent le JSON de l\'API (annotations Gson <code>@SerializedName</code>).</p><table><tr><th>Element</th><th>Role</th></tr><tr><td><code>SplashActivity</code></td><td>2 s, puis redirige : session ouverte → accueil client ou admin, sinon connexion</td></tr><tr><td><code>LoginActivity</code> / <code>RegisterActivity</code></td><td>Authentification Firebase et creation du profil MySQL</td></tr><tr><td><code>HomeClientActivity</code>, <code>ProductListActivity</code>, <code>ProductDetailActivity</code></td><td>Parcours du menu</td></tr><tr><td><code>CartActivity</code>, <code>CheckoutActivity</code></td><td>Panier et validation</td></tr><tr><td><code>OrdersActivity</code>, <code>OrderDetailActivity</code>, <code>ProfileActivity</code></td><td>Suivi des commandes, profil</td></tr><tr><td>Package <code>activities/admin</code></td><td>Dashboard, produits, stock, commandes, ventes, clients</td></tr><tr><td><code>SessionManager</code></td><td>Memorise l\'utilisateur connecte (SharedPreferences)</td></tr><tr><td><code>CartManager</code></td><td>Panier persistant, stocke en JSON avec Gson</td></tr><tr><td><code>DateUtils</code>, <code>ImageUtils</code></td><td>Formatage des dates ISO ; choix de l\'image d\'un produit</td></tr></table>')
P2.append('<h3>8.2 Appels reseau avec Retrofit</h3><p><code>ApiClient</code> cree l\'unique instance Retrofit (adresse du serveur + convertisseur JSON). <code>ApiService</code> declare chaque endpoint comme une methode Java ; les appels sont asynchrones (<code>enqueue</code>) pour ne pas bloquer l\'interface.</p>'+code('''// ApiClient : l'adresse du serveur est compilee dans l'application
private static final String BASE_URL = "http://IP_DU_PC:8081/";   // 10.0.2.2 pour l'emulateur

// ApiService : un endpoint = une methode
@GET("api/produits/categorie/{id}")
Call<List<Produit>> getProduitsByCategorie(@Path("id") Long id);

@POST("api/achats")
Call<Achat> creerCommande(@Body AchatRequest request);'''))
P2.append('<h3>8.3 Authentification</h3><p>La connexion se fait en deux temps : (1) <b>Firebase</b> verifie l\'email et le mot de passe ; (2) l\'application recupere le profil dans MySQL grace a l\'identifiant Firebase (<code>GET /api/clients/firebase/{uid}</code>). Si le profil n\'existe pas encore, il est cree automatiquement. Le role administrateur est detecte par l\'email.</p>'+code('''mAuth.signInWithEmailAndPassword(email, password).addOnSuccessListener(result -> {
    FirebaseUser user = result.getUser();
    apiService.getClientByFirebaseUid(user.getUid()).enqueue(new Callback<Client>() {
        public void onResponse(Call<Client> c, Response<Client> r) {
            if (r.isSuccessful()) openHome(r.body());            // profil trouve
            else createMissingProfile(user.getUid(), email);     // 400/404 : on le cree
        }
        ...
    });
});

boolean isAdmin = Constants.ADMIN_EMAIL.equalsIgnoreCase(email);   // admin@fastfood.com'''))
P2.append('<h3>8.4 Envoi d\'une commande (CheckoutActivity)</h3>'+code('''List<DetailAchatRequest> details = new ArrayList<>();
for (CartItem item : cartManager.getCartItems())
    details.add(new DetailAchatRequest(item.getProduit().getIdProduit(), item.getQuantite()));

AchatRequest request = new AchatRequest(idClient, modeReception, adresse, details);
apiService.creerCommande(request).enqueue(new Callback<Achat>() {
    public void onResponse(Call<Achat> call, Response<Achat> response) {
        if (response.isSuccessful()) {
            cartManager.clearCart();                       // panier vide
            Toast.makeText(..., "Commande confirmee !", ...).show();
            startActivity(new Intent(CheckoutActivity.this, OrdersActivity.class));
        } else { /* message d'erreur */ }
    }
    public void onFailure(Call<Achat> call, Throwable t) { /* serveur injoignable */ }
});'''))
P2.append('<h3>8.5 Images des produits</h3><p>La classe <code>ImageUtils</code> choisit l\'image dans cet ordre : (1) l\'<b>URL</b> du produit si elle existe (photo envoyee par l\'administrateur sur Firebase Storage) ; (2) sinon l\'<b>image integree a l\'application</b> (<code>res/drawable-nodpi/p_&lt;nom&gt;.webp</code>), retrouvee a partir du nom du produit ; (3) sinon une icone par defaut. Les images sont chargees par <b>Glide</b>, qui gere le cache et l\'affichage asynchrone. Les 22 images integrees permettent un affichage sans internet.</p>'+code('''String name = prefix + slug(nom);                 // "Coca-Cola 33cl" -> p_coca_cola_33cl
int resId = context.getResources().getIdentifier(name, "drawable", context.getPackageName());
if (resId != 0) Glide.with(context).load(resId).into(view);'''))

P2.append('<h2 class="pb">9. Flux complet : passer une commande</h2>'+seq+'<p>Ce scenario relie les trois couches. Si une etape echoue (produit epuise, par exemple), la transaction est annulee : rien n\'est enregistre et le stock reste intact.</p>')
P2.append('<h2>10. Tests</h2><p>Le projet contient <b>52 tests automatises</b> (<code>mvn test</code>) :</p><ul><li><b>Tests unitaires des services</b> (Client, Categorie, Produit, Achat, Vente) avec Mockito : creation de commande, stock insuffisant, transitions de statut autorisees et interdites, restitution du stock, creation automatique de la vente.</li><li><b>Test du controleur</b> <code>AchatController</code> avec MockMvc : codes HTTP et JSON des reponses.</li><li>Base <b>H2</b> en memoire pour les tests, sans toucher a MySQL.</li></ul><p>Cote application, un plan de tests manuels (<code>docs/plan-de-tests.md</code>) couvre chaque ecran : connexion, panier, commande, annulation, espace admin.</p>')
P2.append('<h2>11. Deploiement</h2><ol><li><b>Base</b> : importer <code>fastfood_db.sql</code> dans MySQL.</li><li><b>Backend</b> : renseigner le mot de passe MySQL dans <code>application.properties</code> et lancer <code>FastFoodApiApplication</code> (IntelliJ ou <code>mvn spring-boot:run</code>).</li><li><b>Reseau</b> : le telephone et le PC sont sur le meme Wi-Fi ; le port de l\'API est autorise dans le pare-feu Windows.</li><li><b>Application</b> : mettre l\'adresse IP du PC dans <code>BASE_URL</code>, ajouter <code>google-services.json</code> (Firebase), puis <i>Run</i> sur le telephone ou <i>Build &gt; Generate Signed Bundle / APK</i> pour un fichier APK installable.</li></ol>')
P2.append('<h2>12. Difficultes rencontrees et solutions</h2><table><tr><th>Probleme</th><th>Cause</th><th>Solution</th></tr><tr><td>« failed to connect to /IP:8080 »</td><td>Backend arrete, IP changee, pare-feu, ou port 8080 occupe par un autre programme</td><td>Verifier MySQL et le backend, utiliser le port 8081, ouvrir le port dans le pare-feu, mettre la bonne IP dans <code>BASE_URL</code></td></tr><tr><td>Plantage a l\'ouverture des commandes et des ventes</td><td>Les dates arrivent en texte ISO ; <code>SimpleDateFormat.format(String)</code> leve une exception</td><td>Classe <code>DateUtils.format()</code> utilisee partout</td></tr><tr><td>« Profil introuvable sur le serveur »</td><td>Compte Firebase existant mais sans ligne dans la table <code>client</code></td><td>Creation automatique du profil a la connexion</td></tr><tr><td>« Echec de connexion : network error »</td><td>Le telephone n\'avait pas acces a internet (Firebase)</td><td>Changer de reseau ; tester <code>google.com</code> sur le telephone</td></tr><tr><td>Erreurs de compilation / dossier obsolete</td><td>Copie du projet non synchronisee avec le depot</td><td>Cloner le depot GitHub et ne travailler que dans ce dossier</td></tr><tr><td>Images absentes</td><td>Aucune photo en base, internet requis pour les liens</td><td>Images integrees a l\'application (<code>ImageUtils</code>)</td></tr></table>')
P2.append('<h2>13. Limites connues et perspectives</h2><ul><li><b>Securite</b> : l\'API n\'a pas d\'authentification (pas de Spring Security) et le role admin est deduit de l\'email cote application. En production : verifier le jeton Firebase cote serveur, ajouter des roles, utiliser HTTPS (le trafic HTTP en clair n\'est autorise que pour le developpement).</li><li><b>Frais de livraison</b> : le panier affiche 200 DA de livraison, mais le montant enregistre en base est le total des produits seul ; a harmoniser.</li><li><b>Hebergement</b> : l\'API tourne sur un PC local ; un hebergement en ligne rendrait l\'application utilisable partout.</li><li><b>Evolutions</b> : notifications de changement de statut, paiement en ligne, suivi du livreur, statistiques par periode.</li></ul>')

TOC='<ol class="toc"><li>Presentation de l\'application</li><li>Parcours du client</li><li>Espace administrateur</li><li>Cycle de vie d\'une commande</li><li>Architecture generale</li><li>Base de donnees MySQL</li><li>Le backend Spring Boot</li><li>L\'application Android</li><li>Flux complet : passer une commande</li><li>Tests</li><li>Deploiement</li><li>Difficultes rencontrees</li><li>Limites et perspectives</li></ol>'

CSS='''
@page{size:A4;margin:16mm 15mm 18mm}
body{font-family:Segoe UI,Arial,sans-serif;color:#2C3E50;font-size:10.5pt;line-height:1.5}
h1{color:#E84C3D;font-size:32pt;margin:0}
h2{color:#E84C3D;border-bottom:2px solid #E84C3D;padding-bottom:4px;margin:26px 0 12px;break-after:avoid}
h3{margin:18px 0 6px;color:#2C3E50;break-after:avoid} h4{margin:0 0 6px;color:#E84C3D;font-size:12pt}
.pb{break-before:page}
.cover{height:255mm;text-align:center;display:flex;flex-direction:column;justify-content:center}
.cover .sub{color:#7F8C8D;font-size:14pt;margin-top:8px} .cover .id{width:95mm;margin:14mm auto 0;text-align:left}.cover .id td{font-size:12pt;padding:6px 12px}.cover .band{background:#E84C3D;color:#fff;padding:12px;margin:30mm -15mm 0;font-size:13pt}
.part{break-before:page;break-after:page;text-align:center;padding-top:80mm}.part h1{font-size:26pt}.part p{color:#7F8C8D;font-size:13pt}
table{border-collapse:collapse;width:100%;font-size:9.5pt;margin:8px 0;break-inside:auto} tr{break-inside:avoid}
td,th{border:1px solid #ddd;padding:5px 8px;vertical-align:top} th{background:#E84C3D;color:#fff;text-align:left}
.shotrow{display:flex;gap:18px;align-items:flex-start;margin:14px 0;break-inside:avoid}
.shots{display:flex;gap:8px;flex:none}.shots .ph{width:50mm}.shots.n2 .ph{width:42mm}
.ph img{width:100%;display:block;border:1px solid #ccc;border-radius:8px}
.shottxt{flex:1;font-size:10pt}.shottxt p{margin:0 0 7px}
.note{background:#FDEDEB;border-left:4px solid #E84C3D;padding:6px 10px;font-size:9.5pt}
.g{background:#27AE60;color:#fff;border-radius:8px;padding:0 6px}.o{background:#F39C12;color:#fff;border-radius:8px;padding:0 6px}
pre{background:#F6F8FA;border:1px solid #e1e4e8;border-radius:6px;padding:8px 10px;font-family:Consolas,monospace;font-size:7.8pt;line-height:1.35;white-space:pre-wrap;word-break:break-word;margin:6px 0}
code{background:#f2f2f2;padding:0 4px;border-radius:3px;font-size:9pt}
svg{margin:8px 0;break-inside:avoid} ul,ol{margin:6px 0 6px 18px;padding-left:6px}
.toc{columns:2;font-size:11pt;line-height:1.9}
'''
doc=f'''<!DOCTYPE html><html lang="fr"><head><meta charset="utf-8"><title>Rapport FastFood App</title><style>{CSS}</style></head><body>
<div class="cover"><h1>FastFood App</h1><div class="sub">Application mobile de commande de restauration rapide</div><div class="sub">Android · Spring Boot · MySQL · Firebase</div><div class="band">Rapport de projet — fonctionnement general et documentation technique</div>
<div class="id"><table><tr><td><b>Nom et prenom</b></td><td>MERAOU Aymen</td></tr><tr><td><b>Groupe</b></td><td>WIC</td></tr><tr><td><b>Module</b></td><td>Application mobile</td></tr></table></div></div>
<h2 style="break-before:page;margin-top:0">Sommaire</h2>{TOC}
<p><b>Partie I — Fonctionnement general</b> (sections 1 a 4) : ce que fait l\'application, ecran par ecran, avec des captures reelles.<br><b>Partie II — Documentation technique</b> (sections 5 a 13) : architecture, base de donnees, backend, application Android, tests, deploiement.</p>
<div class="part"><h1>Partie I</h1><p>Fonctionnement general de l\'application</p></div>
{"".join(P1)}
<div class="part"><h1>Partie II</h1><p>Documentation technique : base de donnees, backend, frontend, code</p></div>
{"".join(P2)}
</body></html>'''.replace("\\'","'")
open('rapport.html','w',encoding='utf-8').write(doc)
