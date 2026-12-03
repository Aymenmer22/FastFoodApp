package com.fastfood.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DetailAchatDTO {

    @NotNull(message = "L'identifiant du produit est obligatoire")
    private Long idProduit;

    @NotNull(message = "La quantite est obligatoire")
    @Min(value = 1, message = "La quantite doit etre au moins 1")
    private Integer quantite;
}
