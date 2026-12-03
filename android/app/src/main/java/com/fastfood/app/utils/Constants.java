package com.fastfood.app.utils;

public class Constants {

    // Email de l'administrateur (vendeur)
    public static final String ADMIN_EMAIL = "admin@fastfood.com";

    // Seuil d'alerte pour le stock faible
    public static final int SEUIL_STOCK_FAIBLE = 5;

    // Statuts de commande
    public static final String STATUT_EN_PREPARATION = "EN_PREPARATION";
    public static final String STATUT_PRETE = "PRETE";
    public static final String STATUT_LIVREE = "LIVREE";
    public static final String STATUT_ANNULEE = "ANNULEE";

    // Modes de reception
    public static final String MODE_LIVRAISON = "LIVRAISON";
    public static final String MODE_RETRAIT = "RETRAIT";

    // Statuts de paiement
    public static final String PAIEMENT_EN_ATTENTE = "EN_ATTENTE";
    public static final String PAIEMENT_PAYE = "PAYE";

    // Cles pour les extras d'Intent
    public static final String EXTRA_PRODUIT_ID = "produit_id";
    public static final String EXTRA_CATEGORIE_ID = "categorie_id";
    public static final String EXTRA_CATEGORIE_NOM = "categorie_nom";
    public static final String EXTRA_ACHAT_ID = "achat_id";
    public static final String EXTRA_VENTE_ID = "vente_id";
    public static final String EXTRA_CLIENT_ID = "client_id";
    public static final String EXTRA_IS_EDIT = "is_edit";

    private Constants() {}
}
