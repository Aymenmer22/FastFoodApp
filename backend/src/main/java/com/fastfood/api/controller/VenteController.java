package com.fastfood.api.controller;

import com.fastfood.api.dto.StatistiquesDTO;
import com.fastfood.api.entity.Vente;
import com.fastfood.api.service.VenteService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/ventes")
public class VenteController {

    private final VenteService venteService;

    public VenteController(VenteService venteService) {
        this.venteService = venteService;
    }

    // GET /api/ventes - Toutes les ventes
    @GetMapping
    public ResponseEntity<List<Vente>> getAllVentes() {
        return ResponseEntity.ok(venteService.getAllVentes());
    }

    // GET /api/ventes/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Vente> getVenteById(@PathVariable Long id) {
        return ResponseEntity.ok(venteService.getVenteById(id));
    }

    // GET /api/ventes/periode?debut=...&fin=...
    @GetMapping("/periode")
    public ResponseEntity<List<Vente>> getVentesParPeriode(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        return ResponseEntity.ok(venteService.getVentesParPeriode(debut, fin));
    }

    // PUT /api/ventes/{id}/paiement - Confirmer le paiement
    @PutMapping("/{id}/paiement")
    public ResponseEntity<Vente> confirmerPaiement(@PathVariable Long id) {
        return ResponseEntity.ok(venteService.confirmerPaiement(id));
    }

    // GET /api/ventes/statistiques - Tableau de bord
    @GetMapping("/statistiques")
    public ResponseEntity<StatistiquesDTO> getStatistiques() {
        return ResponseEntity.ok(venteService.getStatistiques());
    }

    // GET /api/ventes/chiffre-affaires?debut=...&fin=...
    @GetMapping("/chiffre-affaires")
    public ResponseEntity<BigDecimal> getChiffreAffaires(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        return ResponseEntity.ok(venteService.getChiffreAffairesParPeriode(debut, fin));
    }
}
