package com.fastfood.api.controller;

import com.fastfood.api.entity.Categorie;
import com.fastfood.api.entity.Produit;
import com.fastfood.api.service.CategorieService;
import com.fastfood.api.service.ProduitService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategorieController {

    private final CategorieService categorieService;
    private final ProduitService produitService;

    public CategorieController(CategorieService categorieService, ProduitService produitService) {
        this.categorieService = categorieService;
        this.produitService = produitService;
    }

    // GET /api/categories
    @GetMapping
    public ResponseEntity<List<Categorie>> getAllCategories() {
        return ResponseEntity.ok(categorieService.getAllCategories());
    }

    // GET /api/categories/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Categorie> getCategorieById(@PathVariable Long id) {
        return ResponseEntity.ok(categorieService.getCategorieById(id));
    }

    // POST /api/categories
    @PostMapping
    public ResponseEntity<Categorie> createCategorie(@Valid @RequestBody Categorie categorie) {
        Categorie created = categorieService.createCategorie(categorie);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT /api/categories/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Categorie> updateCategorie(@PathVariable Long id,
                                                      @Valid @RequestBody Categorie categorie) {
        return ResponseEntity.ok(categorieService.updateCategorie(id, categorie));
    }

    // DELETE /api/categories/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategorie(@PathVariable Long id) {
        categorieService.deleteCategorie(id);
        return ResponseEntity.noContent().build();
    }

    // GET /api/categories/{id}/produits
    @GetMapping("/{id}/produits")
    public ResponseEntity<List<Produit>> getProduitsByCategorie(@PathVariable Long id) {
        return ResponseEntity.ok(produitService.getProduitsByCategorie(id));
    }
}
