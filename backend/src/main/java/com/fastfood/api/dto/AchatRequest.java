package com.fastfood.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class AchatRequest {

    @NotNull(message = "L'identifiant du client est obligatoire")
    private Long idClient;

    @NotBlank(message = "Le mode de reception est obligatoire")
    private String modeReception;

    private String adresseLivraison;

    @NotEmpty(message = "La commande doit contenir au moins un produit")
    @Valid
    private List<DetailAchatDTO> details;
}
