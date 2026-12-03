package com.fastfood.api.controller;

import com.fastfood.api.entity.Produit;
import com.fastfood.api.service.ProduitService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/produits")
public class ProduitController {

    private final ProduitService produitService;

    public ProduitController(ProduitService produitService) {
        this.produitService = produitService;
    }

    // GET /api/produits - Tous les produits (admin)
    @GetMapping
    public ResponseEntity<List<Produit>> getAllProduits() {
        return ResponseEntity.ok(produitService.getAllProduits());
    }

    // GET /api/produits/disponibles - Produits disponibles (client)
    @GetMapping("/disponibles")
    public ResponseEntity<List<Produit>> getProduitsDisponibles() {
        return ResponseEntity.ok(produitService.getProduitsDisponibles());
    }

    // GET /api/produits/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Produit> getProduitById(@PathVariable Long id) {
        return ResponseEntity.ok(produitService.getProduitById(id));
    }

    // GET /api/produits/categorie/{idCategorie}
    @GetMapping("/categorie/{idCategorie}")
    public ResponseEntity<List<Produit>> getProduitsByCategorie(@PathVariable Long idCategorie) {
        return ResponseEntity.ok(produitService.getProduitsByCategorie(idCategorie));
    }

    // GET /api/produits/recherche?nom=...
    @GetMapping("/recherche")
    public ResponseEntity<List<Produit>> rechercherProduits(@RequestParam String nom) {
        return ResponseEntity.ok(produitService.rechercherProduits(nom));
    }

    // POST /api/produits?idCategorie=...
    @PostMapping
    public ResponseEntity<Produit> createProduit(@Valid @RequestBody Produit produit,
                                                  @RequestParam Long idCategorie) {
        Produit created = produitService.createProduit(produit, idCategorie);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT /api/produits/{id}?idCategorie=...
    @PutMapping("/{id}")
    public ResponseEntity<Produit> updateProduit(@PathVariable Long id,
                                                  @Valid @RequestBody Produit produit,
                                                  @RequestParam(required = false) Long idCategorie) {
        return ResponseEntity.ok(produitService.updateProduit(id, produit, idCategorie));
    }

    // DELETE /api/produits/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduit(@PathVariable Long id) {
        produitService.deleteProduit(id);
        return ResponseEntity.noContent().build();
    }

    // PUT /api/produits/{id}/stock
    @PutMapping("/{id}/stock")
    public ResponseEntity<Produit> updateStock(@PathVariable Long id,
                                                @RequestBody Map<String, Integer> body) {
        Integer quantite = body.get("quantiteStock");
        if (quantite == null) {
            throw new RuntimeException("Le champ 'quantiteStock' est obligatoire");
        }
        return ResponseEntity.ok(produitService.updateStock(id, quantite));
    }

    // GET /api/produits/stock-faible?seuil=5
    @GetMapping("/stock-faible")
    public ResponseEntity<List<Produit>> getProduitsStockFaible(
            @RequestParam(defaultValue = "5") int seuil) {
        return ResponseEntity.ok(produitService.getProduitsStockFaible(seuil));
    }
}
