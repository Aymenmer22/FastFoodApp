package com.fastfood.app.models;

import com.google.gson.annotations.SerializedName;

public class DetailAchatRequest {

    @SerializedName("idProduit")
    private Long idProduit;

    @SerializedName("quantite")
    private int quantite;

    public DetailAchatRequest() {}

    public DetailAchatRequest(Long idProduit, int quantite) {
        this.idProduit = idProduit;
        this.quantite = quantite;
    }

    public Long getIdProduit() { return idProduit; }
    public void setIdProduit(Long idProduit) { this.idProduit = idProduit; }
    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }
}
