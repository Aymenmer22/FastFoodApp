package com.fastfood.api.service;

import com.fastfood.api.entity.Categorie;
import com.fastfood.api.entity.Produit;
import com.fastfood.api.repository.CategorieRepository;
import com.fastfood.api.repository.ProduitRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProduitServiceTest {

    @Mock
    private ProduitRepository produitRepository;

    @Mock
    private CategorieRepository categorieRepository;

    @InjectMocks
    private ProduitService produitService;

    private Categorie createTestCategorie() {
        Categorie categorie = new Categorie();
        categorie.setIdCategorie(1L);
        categorie.setNomCategorie("Burgers");
        categorie.setDescription("Burgers maison");
        categorie.setDateCreation(LocalDateTime.now());
        return categorie;
    }

    private Produit createTestProduit() {
        Produit produit = new Produit();
        produit.setIdProduit(1L);
        produit.setNomProduit("Classic Burger");
        produit.setDescription("Burger classique avec salade, tomate, oignon");
        produit.setPrix(new BigDecimal("450.00"));
        produit.setImageUrl("https://example.com/burger.jpg");
        produit.setQuantiteStock(50);
        produit.setCategorie(createTestCategorie());
        produit.setDisponibilite(true);
        produit.setDateCreation(LocalDateTime.now());
        produit.setDateModification(LocalDateTime.now());
        return produit;
    }

    @Test
    @DisplayName("Recuperer tous les produits")
    void testGetAllProduits() {
        Produit p1 = createTestProduit();
        Produit p2 = createTestProduit();
        p2.setIdProduit(2L);
        p2.setNomProduit("Cheese Burger");

        when(produitRepository.findAll()).thenReturn(Arrays.asList(p1, p2));

        List<Produit> result = produitService.getAllProduits();

        assertEquals(2, result.size());
        verify(produitRepository).findAll();
    }

    @Test
    @DisplayName("Recuperer les produits disponibles")
    void testGetProduitsDisponibles() {
        Produit p1 = createTestProduit();
        when(produitRepository.findByDisponibiliteTrue()).thenReturn(List.of(p1));

        List<Produit> result = produitService.getProduitsDisponibles();

        assertEquals(1, result.size());
        assertTrue(result.get(0).getDisponibilite());
        verify(produitRepository).findByDisponibiliteTrue();
    }

    @Test
    @DisplayName("Recuperer un produit par ID - Trouve")
    void testGetProduitById_Found() {
        Produit produit = createTestProduit();
        when(produitRepository.findById(1L)).thenReturn(Optional.of(produit));

        Produit result = produitService.getProduitById(1L);

        assertNotNull(result);
        assertEquals("Classic Burger", result.getNomProduit());
        assertEquals(new BigDecimal("450.00"), result.getPrix());
    }

    @Test
    @DisplayName("Recuperer un produit par ID - Non trouve")
    void testGetProduitById_NotFound() {
        when(produitRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> produitService.getProduitById(99L));

        assertTrue(exception.getMessage().contains("Produit non trouve"));
    }

    @Test
    @DisplayName("Creer un produit - Succes")
    void testCreateProduit_Success() {
        Categorie categorie = createTestCategorie();
        Produit produit = createTestProduit();
        produit.setIdProduit(null);
        produit.setCategorie(null);

        when(categorieRepository.findById(1L)).thenReturn(Optional.of(categorie));
        when(produitRepository.save(any(Produit.class))).thenReturn(createTestProduit());

        Produit result = produitService.createProduit(produit, 1L);

        assertNotNull(result);
        assertEquals("Classic Burger", result.getNomProduit());
        assertNotNull(result.getCategorie());
        assertEquals("Burgers", result.getCategorie().getNomCategorie());
        verify(categorieRepository).findById(1L);
        verify(produitRepository).save(any(Produit.class));
    }

    @Test
    @DisplayName("Creer un produit - Categorie non trouvee")
    void testCreateProduit_CategorieNotFound() {
        Produit produit = createTestProduit();
        when(categorieRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> produitService.createProduit(produit, 99L));

        assertTrue(exception.getMessage().contains("Categorie non trouvee"));
        verify(produitRepository, never()).save(any(Produit.class));
    }

    @Test
    @DisplayName("Mettre a jour un produit - Succes")
    void testUpdateProduit_Success() {
        Produit existing = createTestProduit();
        Categorie newCategorie = createTestCategorie();
        newCategorie.setIdCategorie(2L);
        newCategorie.setNomCategorie("Pizzas");

        Produit updated = new Produit();
        updated.setNomProduit("Super Burger");
        updated.setDescription("Burger ameliore");
        updated.setPrix(new BigDecimal("550.00"));
        updated.setImageUrl("https://example.com/super-burger.jpg");
        updated.setDisponibilite(true);

        when(produitRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(categorieRepository.findById(2L)).thenReturn(Optional.of(newCategorie));
        when(produitRepository.save(any(Produit.class))).thenAnswer(inv -> inv.getArgument(0));

        Produit result = produitService.updateProduit(1L, updated, 2L);

        assertEquals("Super Burger", result.getNomProduit());
        assertEquals(new BigDecimal("550.00"), result.getPrix());
        assertEquals("Pizzas", result.getCategorie().getNomCategorie());
    }

    @Test
    @DisplayName("Supprimer un produit")
    void testDeleteProduit() {
        Produit produit = createTestProduit();
        when(produitRepository.findById(1L)).thenReturn(Optional.of(produit));
        doNothing().when(produitRepository).delete(produit);

        assertDoesNotThrow(() -> produitService.deleteProduit(1L));

        verify(produitRepository).delete(produit);
    }

    @Test
    @DisplayName("Mettre a jour le stock - Succes")
    void testUpdateStock_Success() {
        Produit produit = createTestProduit();
        when(produitRepository.findById(1L)).thenReturn(Optional.of(produit));
        when(produitRepository.save(any(Produit.class))).thenAnswer(inv -> inv.getArgument(0));

        Produit result = produitService.updateStock(1L, 100);

        assertEquals(100, result.getQuantiteStock());
        verify(produitRepository).save(produit);
    }

    @Test
    @DisplayName("Mettre a jour le stock - Quantite negative")
    void testUpdateStock_NegativeQuantity() {
        Produit produit = createTestProduit();
        when(produitRepository.findById(1L)).thenReturn(Optional.of(produit));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> produitService.updateStock(1L, -5));

        assertTrue(exception.getMessage().contains("ne peut pas etre negative"));
        verify(produitRepository, never()).save(any(Produit.class));
    }

    @Test
    @DisplayName("Recuperer les produits a stock faible")
    void testGetProduitsStockFaible() {
        Produit produit = createTestProduit();
        produit.setQuantiteStock(3);

        when(produitRepository.findProduitsStockFaible(5)).thenReturn(List.of(produit));

        List<Produit> result = produitService.getProduitsStockFaible(5);

        assertEquals(1, result.size());
        assertTrue(result.get(0).getQuantiteStock() < 5);
    }
}
