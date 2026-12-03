package com.fastfood.app.models;

public class CartItem {

    private Produit produit;
    private int quantite;

    public CartItem() {}

    public CartItem(Produit produit, int quantite) {
        this.produit = produit;
        this.quantite = quantite;
    }

    public Produit getProduit() { return produit; }
    public void setProduit(Produit produit) { this.produit = produit; }
    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }

    public String getNomProduit() { return produit != null ? produit.getNomProduit() : ""; }
    public double getPrix() { return produit != null ? produit.getPrix() : 0; }
    public String getImageUrl() { return produit != null ? produit.getImageUrl() : null; }

    public double getSousTotal() {
        return produit.getPrix() * quantite;
    }
}
