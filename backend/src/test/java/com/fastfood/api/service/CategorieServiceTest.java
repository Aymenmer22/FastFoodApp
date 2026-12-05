package com.fastfood.api.service;

import com.fastfood.api.entity.Categorie;
import com.fastfood.api.repository.CategorieRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategorieServiceTest {

    @Mock
    private CategorieRepository categorieRepository;

    @InjectMocks
    private CategorieService categorieService;

    private Categorie createTestCategorie() {
        Categorie categorie = new Categorie();
        categorie.setIdCategorie(1L);
        categorie.setNomCategorie("Burgers");
        categorie.setDescription("Nos delicieux burgers faits maison");
        categorie.setImageUrl("https://example.com/burgers.jpg");
        categorie.setDateCreation(LocalDateTime.now());
        return categorie;
    }

    @Test
    @DisplayName("Recuperer toutes les categories")
    void testGetAllCategories() {
        Categorie cat1 = createTestCategorie();
        Categorie cat2 = createTestCategorie();
        cat2.setIdCategorie(2L);
        cat2.setNomCategorie("Pizzas");

        when(categorieRepository.findAll()).thenReturn(Arrays.asList(cat1, cat2));

        List<Categorie> result = categorieService.getAllCategories();

        assertEquals(2, result.size());
        assertEquals("Burgers", result.get(0).getNomCategorie());
        assertEquals("Pizzas", result.get(1).getNomCategorie());
        verify(categorieRepository).findAll();
    }

    @Test
    @DisplayName("Recuperer une categorie par ID - Trouvee")
    void testGetCategorieById_Found() {
        Categorie categorie = createTestCategorie();
        when(categorieRepository.findById(1L)).thenReturn(Optional.of(categorie));

        Categorie result = categorieService.getCategorieById(1L);

        assertNotNull(result);
        assertEquals("Burgers", result.getNomCategorie());
        verify(categorieRepository).findById(1L);
    }

    @Test
    @DisplayName("Recuperer une categorie par ID - Non trouvee")
    void testGetCategorieById_NotFound() {
        when(categorieRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> categorieService.getCategorieById(99L));

        assertTrue(exception.getMessage().contains("Categorie non trouvee"));
    }

    @Test
    @DisplayName("Creer une categorie")
    void testCreateCategorie() {
        Categorie categorie = createTestCategorie();
        categorie.setIdCategorie(null);

        when(categorieRepository.save(any(Categorie.class))).thenReturn(createTestCategorie());

        Categorie result = categorieService.createCategorie(categorie);

        assertNotNull(result);
        assertNotNull(result.getIdCategorie());
        assertEquals("Burgers", result.getNomCategorie());
        verify(categorieRepository).save(any(Categorie.class));
    }

    @Test
    @DisplayName("Mettre a jour une categorie")
    void testUpdateCategorie() {
        Categorie existing = createTestCategorie();
        Categorie updated = new Categorie();
        updated.setNomCategorie("Burgers Premium");
        updated.setDescription("Nos burgers premium");
        updated.setImageUrl("https://example.com/burgers-premium.jpg");

        when(categorieRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(categorieRepository.save(any(Categorie.class))).thenAnswer(inv -> inv.getArgument(0));

        Categorie result = categorieService.updateCategorie(1L, updated);

        assertEquals("Burgers Premium", result.getNomCategorie());
        assertEquals("Nos burgers premium", result.getDescription());
        verify(categorieRepository).save(existing);
    }

    @Test
    @DisplayName("Supprimer une categorie")
    void testDeleteCategorie() {
        Categorie categorie = createTestCategorie();
        when(categorieRepository.findById(1L)).thenReturn(Optional.of(categorie));
        doNothing().when(categorieRepository).delete(categorie);

        assertDoesNotThrow(() -> categorieService.deleteCategorie(1L));

        verify(categorieRepository).findById(1L);
        verify(categorieRepository).delete(categorie);
    }
}
