package com.fastfood.api.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "produit")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Produit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_produit")
    private Long idProduit;

    @NotBlank(message = "Le nom du produit est obligatoire")
    @Column(name = "nom_produit", nullable = false, length = 200)
    private String nomProduit;

    @Column(length = 1000)
    private String description;

    @NotNull(message = "Le prix est obligatoire")
    @DecimalMin(value = "0.01", message = "Le prix doit etre superieur a 0")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prix;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @NotNull
    @Min(value = 0, message = "Le stock ne peut pas etre negatif")
    @Column(name = "quantite_stock", nullable = false)
    private Integer quantiteStock = 0;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_categorie", nullable = false)
    private Categorie categorie;

    @NotNull
    @Column(nullable = false)
    private Boolean disponibilite = true;

    @Column(name = "date_creation", updatable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    @OneToMany(mappedBy = "produit", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<DetailAchat> detailAchats = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        this.dateCreation = LocalDateTime.now();
        this.dateModification = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.dateModification = LocalDateTime.now();
    }
}
