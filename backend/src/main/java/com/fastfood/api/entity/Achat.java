package com.fastfood.api.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "achat")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Achat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_achat")
    private Long idAchat;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_client", nullable = false)
    private Client client;

    @Column(name = "date_achat", updatable = false)
    private LocalDateTime dateAchat;

    @Column(name = "montant_total", precision = 10, scale = 2)
    private BigDecimal montantTotal = BigDecimal.ZERO;

    @NotNull(message = "Le mode de reception est obligatoire")
    @Column(name = "mode_reception", nullable = false, length = 20)
    private String modeReception;

    @Column(name = "adresse_livraison", length = 500)
    private String adresseLivraison;

    @Column(nullable = false, length = 20)
    private String statut = "EN_PREPARATION";

    @Column(name = "mode_paiement", nullable = false, length = 30)
    private String modePaiement = "A_LA_RECEPTION";

    @OneToMany(mappedBy = "achat", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<DetailAchat> details = new ArrayList<>();

    @OneToOne(mappedBy = "achat", fetch = FetchType.LAZY)
    @JsonIgnore
    private Vente vente;

    @PrePersist
    protected void onCreate() {
        this.dateAchat = LocalDateTime.now();
        if (this.statut == null) this.statut = "EN_PREPARATION";
        if (this.modePaiement == null) this.modePaiement = "A_LA_RECEPTION";
    }
}
