package com.fastfood.app.models;

import com.google.gson.annotations.SerializedName;

public class StatistiquesDTO {

    @SerializedName("nombreTotalCommandes")
    private long nombreTotalCommandes;

    @SerializedName("commandesEnPreparation")
    private long commandesEnPreparation;

    @SerializedName("commandesPretes")
    private long commandesPretes;

    @SerializedName("commandesLivrees")
    private long commandesLivrees;

    @SerializedName("commandesAnnulees")
    private long commandesAnnulees;

    @SerializedName("nombreVentesPayees")
    private long nombreVentesPayees;

    @SerializedName("chiffreAffairesTotal")
    private double chiffreAffairesTotal;

    @SerializedName("nombreClients")
    private long nombreClients;

    @SerializedName("nombreProduits")
    private long nombreProduits;

    @SerializedName("produitsStockFaible")
    private long produitsStockFaible;

    public long getNombreTotalCommandes() { return nombreTotalCommandes; }
    public long getCommandesEnPreparation() { return commandesEnPreparation; }
    public long getCommandesPretes() { return commandesPretes; }
    public long getCommandesLivrees() { return commandesLivrees; }
    public long getCommandesAnnulees() { return commandesAnnulees; }
    public long getNombreVentesPayees() { return nombreVentesPayees; }
    public double getChiffreAffairesTotal() { return chiffreAffairesTotal; }
    public long getNombreClients() { return nombreClients; }
    public long getNombreProduits() { return nombreProduits; }
    public long getProduitsStockFaible() { return produitsStockFaible; }
}
