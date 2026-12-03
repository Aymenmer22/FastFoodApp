package com.fastfood.app.models;

import com.google.gson.annotations.SerializedName;

public class Produit {

    @SerializedName("idProduit")
    private Long idProduit;

    @SerializedName("nomProduit")
    private String nomProduit;

    @SerializedName("description")
    private String description;

    @SerializedName("prix")
    private double prix;

    @SerializedName("imageUrl")
    private String imageUrl;

    @SerializedName("quantiteStock")
    private int quantiteStock;

    @SerializedName("categorie")
    private Categorie categorie;

    @SerializedName("disponibilite")
    private boolean disponibilite;

    public Produit() {}

    public Long getIdProduit() { return idProduit; }
    public void setIdProduit(Long idProduit) { this.idProduit = idProduit; }
    public String getNomProduit() { return nomProduit; }
    public void setNomProduit(String nomProduit) { this.nomProduit = nomProduit; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getPrix() { return prix; }
    public void setPrix(double prix) { this.prix = prix; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public int getQuantiteStock() { return quantiteStock; }
    public void setQuantiteStock(int quantiteStock) { this.quantiteStock = quantiteStock; }
    public Categorie getCategorie() { return categorie; }
    public void setCategorie(Categorie categorie) { this.categorie = categorie; }
    public boolean isDisponibilite() { return disponibilite; }
    public boolean getDisponibilite() { return disponibilite; }
    public void setDisponibilite(boolean disponibilite) { this.disponibilite = disponibilite; }

    public boolean isEnStock() { return quantiteStock > 0 && disponibilite; }
}
