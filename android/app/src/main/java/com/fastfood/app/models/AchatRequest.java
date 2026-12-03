package com.fastfood.app.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class AchatRequest {

    @SerializedName("idClient")
    private Long idClient;

    @SerializedName("modeReception")
    private String modeReception;

    @SerializedName("adresseLivraison")
    private String adresseLivraison;

    @SerializedName("details")
    private List<DetailAchatRequest> details;

    public AchatRequest() {}

    public AchatRequest(Long idClient, String modeReception, String adresseLivraison,
                        List<DetailAchatRequest> details) {
        this.idClient = idClient;
        this.modeReception = modeReception;
        this.adresseLivraison = adresseLivraison;
        this.details = details;
    }

    public Long getIdClient() { return idClient; }
    public void setIdClient(Long idClient) { this.idClient = idClient; }
    public String getModeReception() { return modeReception; }
    public void setModeReception(String modeReception) { this.modeReception = modeReception; }
    public String getAdresseLivraison() { return adresseLivraison; }
    public void setAdresseLivraison(String adresseLivraison) { this.adresseLivraison = adresseLivraison; }
    public List<DetailAchatRequest> getDetails() { return details; }
    public void setDetails(List<DetailAchatRequest> details) { this.details = details; }
}
