package com.fastfood.api.service;

import com.fastfood.api.entity.Categorie;
import com.fastfood.api.entity.Produit;
import com.fastfood.api.repository.CategorieRepository;
import com.fastfood.api.repository.ProduitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProduitService {

    private final ProduitRepository produitRepository;
    private final CategorieRepository categorieRepository;

    public ProduitService(ProduitRepository produitRepository, CategorieRepository categorieRepository) {
        this.produitRepository = produitRepository;
        this.categorieRepository = categorieRepository;
    }

    public List<Produit> getAllProduits() {
        return produitRepository.findAll();
    }

    public List<Produit> getProduitsDisponibles() {
        return produitRepository.findByDisponibiliteTrue();
    }

    public Produit getProduitById(Long id) {
        return produitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit non trouve avec l'id : " + id));
    }

    public List<Produit> getProduitsByCategorie(Long idCategorie) {
        return produitRepository.findByCategorieIdCategorieAndDisponibiliteTrue(idCategorie);
    }

    public List<Produit> rechercherProduits(String nom) {
        return produitRepository.findByNomProduitContainingIgnoreCase(nom);
    }

    public Produit createProduit(Produit produit, Long idCategorie) {
        Categorie categorie = categorieRepository.findById(idCategorie)
                .orElseThrow(() -> new RuntimeException("Categorie non trouvee avec l'id : " + idCategorie));
        produit.setCategorie(categorie);
        return produitRepository.save(produit);
    }

    public Produit updateProduit(Long id, Produit produitDetails, Long idCategorie) {
        Produit produit = getProduitById(id);
        produit.setNomProduit(produitDetails.getNomProduit());
        produit.setDescription(produitDetails.getDescription());
        produit.setPrix(produitDetails.getPrix());
        produit.setImageUrl(produitDetails.getImageUrl());
        produit.setDisponibilite(produitDetails.getDisponibilite());

        if (idCategorie != null) {
            Categorie categorie = categorieRepository.findById(idCategorie)
                    .orElseThrow(() -> new RuntimeException("Categorie non trouvee avec l'id : " + idCategorie));
            produit.setCategorie(categorie);
        }

        return produitRepository.save(produit);
    }

    public void deleteProduit(Long id) {
        Produit produit = getProduitById(id);
        produitRepository.delete(produit);
    }

    public Produit updateStock(Long id, int nouvelleQuantite) {
        Produit produit = getProduitById(id);
        if (nouvelleQuantite < 0) {
            throw new RuntimeException("La quantite de stock ne peut pas etre negative");
        }
        produit.setQuantiteStock(nouvelleQuantite);
        return produitRepository.save(produit);
    }

    public List<Produit> getProduitsStockFaible(int seuil) {
        return produitRepository.findProduitsStockFaible(seuil);
    }
}
