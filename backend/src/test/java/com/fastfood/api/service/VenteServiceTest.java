package com.fastfood.api.service;

import com.fastfood.api.dto.StatistiquesDTO;
import com.fastfood.api.entity.Achat;
import com.fastfood.api.entity.Vente;
import com.fastfood.api.repository.AchatRepository;
import com.fastfood.api.repository.ClientRepository;
import com.fastfood.api.repository.ProduitRepository;
import com.fastfood.api.repository.VenteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VenteServiceTest {

    @Mock
    private VenteRepository venteRepository;

    @Mock
    private AchatRepository achatRepository;

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private ProduitRepository produitRepository;

    @InjectMocks
    private VenteService venteService;

    @Test
    void testGetAllVentes() {
        Vente v1 = buildVente(1L, "EN_ATTENTE", new BigDecimal("2500.00"));
        Vente v2 = buildVente(2L, "PAYE", new BigDecimal("3200.00"));
        when(venteRepository.findAllByOrderByDateVenteDesc()).thenReturn(List.of(v1, v2));

        List<Vente> result = venteService.getAllVentes();

        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).getIdVente());
        verify(venteRepository).findAllByOrderByDateVenteDesc();
    }

    @Test
    void testGetVenteById_Found() {
        Vente vente = buildVente(1L, "EN_ATTENTE", new BigDecimal("1500.00"));
        when(venteRepository.findById(1L)).thenReturn(Optional.of(vente));

        Vente result = venteService.getVenteById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getIdVente());
        assertEquals("EN_ATTENTE", result.getStatutPaiement());
    }

    @Test
    void testGetVenteById_NotFound() {
        when(venteRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> venteService.getVenteById(99L));

        assertTrue(exception.getMessage().contains("99"));
    }

    @Test
    void testConfirmerPaiement_Success() {
        Vente vente = buildVente(1L, "EN_ATTENTE", new BigDecimal("2000.00"));
        when(venteRepository.findById(1L)).thenReturn(Optional.of(vente));
        when(venteRepository.save(any(Vente.class))).thenAnswer(inv -> inv.getArgument(0));

        Vente result = venteService.confirmerPaiement(1L);

        assertEquals("PAYE", result.getStatutPaiement());
        verify(venteRepository).save(vente);
    }

    @Test
    void testConfirmerPaiement_DejaPayee() {
        Vente vente = buildVente(1L, "PAYE", new BigDecimal("2000.00"));
        when(venteRepository.findById(1L)).thenReturn(Optional.of(vente));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> venteService.confirmerPaiement(1L));

        assertTrue(exception.getMessage().contains("deja"));
        verify(venteRepository, never()).save(any());
    }

    @Test
    void testGetStatistiques() {
        when(achatRepository.count()).thenReturn(10L);
        when(achatRepository.findByStatut("EN_PREPARATION")).thenReturn(buildAchatList(3));
        when(achatRepository.findByStatut("PRETE")).thenReturn(buildAchatList(2));
        when(achatRepository.findByStatut("LIVREE")).thenReturn(buildAchatList(4));
        when(achatRepository.findByStatut("ANNULEE")).thenReturn(buildAchatList(1));
        when(venteRepository.compterVentesPayees()).thenReturn(3L);
        when(venteRepository.calculerChiffreAffairesTotal()).thenReturn(new BigDecimal("15000.00"));
        when(clientRepository.count()).thenReturn(5L);
        when(produitRepository.count()).thenReturn(17L);
        when(produitRepository.findProduitsStockFaible(5)).thenReturn(buildProduitList(2));

        StatistiquesDTO stats = venteService.getStatistiques();

        assertNotNull(stats);
        assertEquals(10L, stats.getNombreTotalCommandes());
        assertEquals(3L, stats.getCommandesEnPreparation());
        assertEquals(2L, stats.getCommandesPretes());
        assertEquals(4L, stats.getCommandesLivrees());
        assertEquals(1L, stats.getCommandesAnnulees());
        assertEquals(3L, stats.getNombreVentesPayees());
        assertEquals(new BigDecimal("15000.00"), stats.getChiffreAffairesTotal());
        assertEquals(5L, stats.getNombreClients());
        assertEquals(17L, stats.getNombreProduits());
        assertEquals(2L, stats.getProduitsStockFaible());
    }

    @Test
    void testGetChiffreAffairesParPeriode() {
        LocalDateTime debut = LocalDateTime.of(2026, 1, 1, 0, 0);
        LocalDateTime fin = LocalDateTime.of(2026, 12, 31, 23, 59);
        when(venteRepository.calculerChiffreAffairesParPeriode(debut, fin))
                .thenReturn(new BigDecimal("8500.00"));

        BigDecimal ca = venteService.getChiffreAffairesParPeriode(debut, fin);

        assertEquals(new BigDecimal("8500.00"), ca);
    }

    @Test
    void testGetChiffreAffairesParPeriode_Null() {
        LocalDateTime debut = LocalDateTime.of(2026, 6, 1, 0, 0);
        LocalDateTime fin = LocalDateTime.of(2026, 6, 30, 23, 59);
        when(venteRepository.calculerChiffreAffairesParPeriode(debut, fin)).thenReturn(null);

        BigDecimal ca = venteService.getChiffreAffairesParPeriode(debut, fin);

        assertEquals(BigDecimal.ZERO, ca);
    }

    private Vente buildVente(Long id, String statutPaiement, BigDecimal montant) {
        Vente vente = new Vente();
        vente.setIdVente(id);
        vente.setStatutPaiement(statutPaiement);
        vente.setMontantTotal(montant);
        vente.setDateVente(LocalDateTime.now());
        return vente;
    }

    private List<Achat> buildAchatList(int count) {
        List<Achat> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Achat a = new Achat();
            a.setIdAchat((long) (i + 1));
            list.add(a);
        }
        return list;
    }

    private List<com.fastfood.api.entity.Produit> buildProduitList(int count) {
        List<com.fastfood.api.entity.Produit> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            com.fastfood.api.entity.Produit p = new com.fastfood.api.entity.Produit();
            p.setIdProduit((long) (i + 1));
            list.add(p);
        }
        return list;
    }
}
