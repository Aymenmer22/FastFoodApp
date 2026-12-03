package com.fastfood.api.repository;

import com.fastfood.api.entity.Produit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProduitRepository extends JpaRepository<Produit, Long> {

    List<Produit> findByCategorieIdCategorie(Long idCategorie);

    List<Produit> findByDisponibiliteTrue();

    List<Produit> findByCategorieIdCategorieAndDisponibiliteTrue(Long idCategorie);

    List<Produit> findByNomProduitContainingIgnoreCase(String nom);

    @Query("SELECT p FROM Produit p WHERE p.quantiteStock < :seuil AND p.disponibilite = true")
    List<Produit> findProduitsStockFaible(int seuil);
}
