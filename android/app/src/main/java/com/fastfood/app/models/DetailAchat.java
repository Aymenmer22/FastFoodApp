package com.fastfood.app.models;

import com.google.gson.annotations.SerializedName;

public class DetailAchat {

    @SerializedName("idDetail")
    private Long idDetail;

    @SerializedName("produit")
    private Produit produit;

    @SerializedName("quantite")
    private int quantite;

    @SerializedName("prixUnitaire")
    private double prixUnitaire;

    @SerializedName("sousTotal")
    private double sousTotal;

    public DetailAchat() {}

    public Long getIdDetail() { return idDetail; }
    public void setIdDetail(Long idDetail) { this.idDetail = idDetail; }
    public Produit getProduit() { return produit; }
    public void setProduit(Produit produit) { this.produit = produit; }
    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }
    public double getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(double prixUnitaire) { this.prixUnitaire = prixUnitaire; }
    public double getSousTotal() { return sousTotal; }
    public void setSousTotal(double sousTotal) { this.sousTotal = sousTotal; }
}
