package com.fastfood.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatistiquesDTO {

    private Long nombreTotalCommandes;
    private Long commandesEnPreparation;
    private Long commandesPretes;
    private Long commandesLivrees;
    private Long commandesAnnulees;
    private Long nombreVentesPayees;
    private BigDecimal chiffreAffairesTotal;
    private Long nombreClients;
    private Long nombreProduits;
    private Long produitsStockFaible;
}
