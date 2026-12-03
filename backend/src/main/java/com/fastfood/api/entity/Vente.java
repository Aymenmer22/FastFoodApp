package com.fastfood.api.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "vente")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Vente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_vente")
    private Long idVente;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_achat", nullable = false, unique = true)
    private Achat achat;

    @Column(name = "date_vente", updatable = false)
    private LocalDateTime dateVente;

    @Column(name = "montant_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal montantTotal;

    @Column(name = "statut_paiement", nullable = false, length = 20)
    private String statutPaiement = "EN_ATTENTE";

    @PrePersist
    protected void onCreate() {
        this.dateVente = LocalDateTime.now();
        if (this.statutPaiement == null) this.statutPaiement = "EN_ATTENTE";
    }
}
