package com.fastfood.app.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Achat {

    @SerializedName("idAchat")
    private Long idAchat;

    @SerializedName("client")
    private Client client;

    @SerializedName("dateAchat")
    private String dateAchat;

    @SerializedName("montantTotal")
    private double montantTotal;

    @SerializedName("modeReception")
    private String modeReception;

    @SerializedName("adresseLivraison")
    private String adresseLivraison;

    @SerializedName("statut")
    private String statut;

    @SerializedName("modePaiement")
    private String modePaiement;

    @SerializedName("details")
    private List<DetailAchat> details;

    public Achat() {}

    public Long getIdAchat() { return idAchat; }
    public void setIdAchat(Long idAchat) { this.idAchat = idAchat; }
    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
    public String getDateAchat() { return dateAchat; }
    public void setDateAchat(String dateAchat) { this.dateAchat = dateAchat; }
    public double getMontantTotal() { return montantTotal; }
    public void setMontantTotal(double montantTotal) { this.montantTotal = montantTotal; }
    public String getModeReception() { return modeReception; }
    public void setModeReception(String modeReception) { this.modeReception = modeReception; }
    public String getAdresseLivraison() { return adresseLivraison; }
    public void setAdresseLivraison(String adresseLivraison) { this.adresseLivraison = adresseLivraison; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public String getModePaiement() { return modePaiement; }
    public void setModePaiement(String modePaiement) { this.modePaiement = modePaiement; }
    public List<DetailAchat> getDetails() { return details; }
    public void setDetails(List<DetailAchat> details) { this.details = details; }
}
