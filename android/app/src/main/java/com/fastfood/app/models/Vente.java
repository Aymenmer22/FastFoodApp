package com.fastfood.app.models;

import com.google.gson.annotations.SerializedName;

public class Vente {

    @SerializedName("idVente")
    private Long idVente;

    @SerializedName("achat")
    private Achat achat;

    @SerializedName("dateVente")
    private String dateVente;

    @SerializedName("montantTotal")
    private double montantTotal;

    @SerializedName("statutPaiement")
    private String statutPaiement;

    public Vente() {}

    public Long getIdVente() { return idVente; }
    public void setIdVente(Long idVente) { this.idVente = idVente; }
    public Achat getAchat() { return achat; }
    public void setAchat(Achat achat) { this.achat = achat; }
    public String getDateVente() { return dateVente; }
    public void setDateVente(String dateVente) { this.dateVente = dateVente; }
    public double getMontantTotal() { return montantTotal; }
    public void setMontantTotal(double montantTotal) { this.montantTotal = montantTotal; }
    public String getStatutPaiement() { return statutPaiement; }
    public void setStatutPaiement(String statutPaiement) { this.statutPaiement = statutPaiement; }
}
