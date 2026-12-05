package com.fastfood.api.service;

import com.fastfood.api.dto.AchatRequest;
import com.fastfood.api.dto.DetailAchatDTO;
import com.fastfood.api.entity.*;
import com.fastfood.api.repository.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AchatServiceTest {

    @Mock
    private AchatRepository achatRepository;

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private ProduitRepository produitRepository;

    @Mock
    private DetailAchatRepository detailAchatRepository;

    @Mock
    private VenteRepository venteRepository;

    @InjectMocks
    private AchatService achatService;

    // ========== Helpers ==========

    private Client createTestClient() {
        Client client = new Client();
        client.setIdClient(1L);
        client.setNom("Dupont");
        client.setPrenom("Jean");
        client.setEmail("jean.dupont@email.com");
        client.setTelephone("0612345678");
        client.setFirebaseUid("firebase_uid_123");
        client.setAdresse("12 Rue de la Paix, Alger");
        client.setDateInscription(LocalDateTime.now());
        return client;
    }

    private Categorie createTestCategorie() {
        Categorie categorie = new Categorie();
        categorie.setIdCategorie(1L);
        categorie.setNomCategorie("Burgers");
        categorie.setDateCreation(LocalDateTime.now());
        return categorie;
    }

    private Produit createTestProduit(Long id, String nom, BigDecimal prix, int stock) {
        Produit produit = new Produit();
        produit.setIdProduit(id);
        produit.setNomProduit(nom);
        produit.setDescription("Description " + nom);
        produit.setPrix(prix);
        produit.setQuantiteStock(stock);
        produit.setCategorie(createTestCategorie());
        produit.setDisponibilite(true);
        produit.setDateCreation(LocalDateTime.now());
        produit.setDateModification(LocalDateTime.now());
        return produit;
    }

    private Achat createTestAchat(String statut) {
        Achat achat = new Achat();
        achat.setIdAchat(1L);
        achat.setClient(createTestClient());
        achat.setDateAchat(LocalDateTime.now());
        achat.setMontantTotal(new BigDecimal("1200.00"));
        achat.setModeReception("LIVRAISON");
        achat.setAdresseLivraison("12 Rue Test, Alger");
        achat.setStatut(statut);
        achat.setModePaiement("A_LA_RECEPTION");
        achat.setDetails(new ArrayList<>());
        return achat;
    }

    private AchatRequest createTestAchatRequest() {
        AchatRequest request = new AchatRequest();
        request.setIdClient(1L);
        request.setModeReception("LIVRAISON");
        request.setAdresseLivraison("12 Rue Test, Alger");

        DetailAchatDTO detail1 = new DetailAchatDTO();
        detail1.setIdProduit(1L);
        detail1.setQuantite(2);

        DetailAchatDTO detail2 = new DetailAchatDTO();
        detail2.setIdProduit(2L);
        detail2.setQuantite(3);

        request.setDetails(Arrays.asList(detail1, detail2));
        return request;
    }

    // ========== Tests de creation de commande ==========

    @Test
    @DisplayName("Creer une commande - Succes avec 2 produits")
    void testCreerCommande_Success() {
        Client client = createTestClient();
        Produit burger = createTestProduit(1L, "Classic Burger", new BigDecimal("450.00"), 50);
        Produit pizza = createTestProduit(2L, "Pizza Margherita", new BigDecimal("600.00"), 30);
        AchatRequest request = createTestAchatRequest();

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(produitRepository.findById(1L)).thenReturn(Optional.of(burger));
        when(produitRepository.findById(2L)).thenReturn(Optional.of(pizza));

        when(achatRepository.save(any(Achat.class))).thenAnswer(inv -> {
            Achat a = inv.getArgument(0);
            if (a.getIdAchat() == null) a.setIdAchat(1L);
            return a;
        });
        when(detailAchatRepository.save(any(DetailAchat.class))).thenAnswer(inv -> inv.getArgument(0));
        when(produitRepository.save(any(Produit.class))).thenAnswer(inv -> inv.getArgument(0));

        Achat result = achatService.creerCommande(request);

        assertNotNull(result);
        assertEquals("EN_PREPARATION", result.getStatut());
        // 2 * 450 + 3 * 600 = 900 + 1800 = 2700
        assertEquals(new BigDecimal("2700.00"), result.getMontantTotal());
        assertEquals(48, burger.getQuantiteStock()); // 50 - 2
        assertEquals(27, pizza.getQuantiteStock());   // 30 - 3

        verify(achatRepository, times(2)).save(any(Achat.class));
        verify(detailAchatRepository, times(2)).save(any(DetailAchat.class));
        verify(produitRepository, times(2)).save(any(Produit.class));
    }

    @Test
    @DisplayName("Creer une commande - Client non trouve")
    void testCreerCommande_ClientNotFound() {
        AchatRequest request = createTestAchatRequest();
        when(clientRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> achatService.creerCommande(request));

        assertTrue(exception.getMessage().contains("Client non trouve"));
        verify(achatRepository, never()).save(any(Achat.class));
    }

    @Test
    @DisplayName("Creer une commande - Produit non disponible")
    void testCreerCommande_ProduitNotDisponible() {
        Client client = createTestClient();
        Produit burger = createTestProduit(1L, "Classic Burger", new BigDecimal("450.00"), 50);
        burger.setDisponibilite(false);
        AchatRequest request = createTestAchatRequest();

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(achatRepository.save(any(Achat.class))).thenAnswer(inv -> {
            Achat a = inv.getArgument(0);
            a.setIdAchat(1L);
            return a;
        });
        when(produitRepository.findById(1L)).thenReturn(Optional.of(burger));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> achatService.creerCommande(request));

        assertTrue(exception.getMessage().contains("n'est pas disponible"));
    }

    @Test
    @DisplayName("Creer une commande - Stock insuffisant")
    void testCreerCommande_StockInsuffisant() {
        Client client = createTestClient();
        Produit burger = createTestProduit(1L, "Classic Burger", new BigDecimal("450.00"), 1); // stock = 1, demande = 2
        AchatRequest request = createTestAchatRequest();

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(achatRepository.save(any(Achat.class))).thenAnswer(inv -> {
            Achat a = inv.getArgument(0);
            a.setIdAchat(1L);
            return a;
        });
        when(produitRepository.findById(1L)).thenReturn(Optional.of(burger));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> achatService.creerCommande(request));

        assertTrue(exception.getMessage().contains("Stock insuffisant"));
    }

    @Test
    @DisplayName("Creer une commande - Livraison sans adresse")
    void testCreerCommande_LivraisonSansAdresse() {
        Client client = createTestClient();
        AchatRequest request = createTestAchatRequest();
        request.setAdresseLivraison("");

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> achatService.creerCommande(request));

        assertTrue(exception.getMessage().contains("adresse de livraison est obligatoire"));
    }

    // ========== Tests de changement de statut ==========

    @Test
    @DisplayName("Changer statut - EN_PREPARATION vers PRETE")
    void testChangerStatut_EnPreparationToPrete() {
        Achat achat = createTestAchat("EN_PREPARATION");
        when(achatRepository.findById(1L)).thenReturn(Optional.of(achat));
        when(achatRepository.save(any(Achat.class))).thenAnswer(inv -> inv.getArgument(0));

        Achat result = achatService.changerStatut(1L, "PRETE");

        assertEquals("PRETE", result.getStatut());
        verify(achatRepository).save(achat);
    }

    @Test
    @DisplayName("Changer statut - PRETE vers LIVREE (cree une vente automatiquement)")
    void testChangerStatut_PreteToLivree() {
        Achat achat = createTestAchat("PRETE");
        when(achatRepository.findById(1L)).thenReturn(Optional.of(achat));
        when(achatRepository.save(any(Achat.class))).thenAnswer(inv -> inv.getArgument(0));
        when(venteRepository.findByAchatIdAchat(1L)).thenReturn(Optional.empty());
        when(venteRepository.save(any(Vente.class))).thenAnswer(inv -> inv.getArgument(0));

        Achat result = achatService.changerStatut(1L, "LIVREE");

        assertEquals("LIVREE", result.getStatut());
        verify(venteRepository).save(any(Vente.class));
    }

    @Test
    @DisplayName("Changer statut - EN_PREPARATION vers ANNULEE (restaure le stock)")
    void testChangerStatut_EnPreparationToAnnulee() {
        Achat achat = createTestAchat("EN_PREPARATION");
        Produit burger = createTestProduit(1L, "Classic Burger", new BigDecimal("450.00"), 48);

        DetailAchat detail = new DetailAchat();
        detail.setIdDetail(1L);
        detail.setAchat(achat);
        detail.setProduit(burger);
        detail.setQuantite(2);
        detail.setPrixUnitaire(new BigDecimal("450.00"));
        detail.setSousTotal(new BigDecimal("900.00"));

        when(achatRepository.findById(1L)).thenReturn(Optional.of(achat));
        when(detailAchatRepository.findByAchatIdAchat(1L)).thenReturn(List.of(detail));
        when(produitRepository.save(any(Produit.class))).thenAnswer(inv -> inv.getArgument(0));
        when(achatRepository.save(any(Achat.class))).thenAnswer(inv -> inv.getArgument(0));

        Achat result = achatService.changerStatut(1L, "ANNULEE");

        assertEquals("ANNULEE", result.getStatut());
        assertEquals(50, burger.getQuantiteStock()); // 48 + 2 restaures
        verify(produitRepository).save(burger);
    }

    @Test
    @DisplayName("Changer statut - LIVREE vers ANNULEE (interdit)")
    void testChangerStatut_LivreeToAnnulee_Invalid() {
        Achat achat = createTestAchat("LIVREE");
        when(achatRepository.findById(1L)).thenReturn(Optional.of(achat));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> achatService.changerStatut(1L, "ANNULEE"));

        assertTrue(exception.getMessage().contains("Transition de statut non autorisee"));
        verify(achatRepository, never()).save(any(Achat.class));
    }

    @Test
    @DisplayName("Changer statut - ANNULEE vers un autre statut (interdit)")
    void testChangerStatut_AnnuleeToAny_Invalid() {
        Achat achat = createTestAchat("ANNULEE");
        when(achatRepository.findById(1L)).thenReturn(Optional.of(achat));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> achatService.changerStatut(1L, "EN_PREPARATION"));

        assertTrue(exception.getMessage().contains("Transition de statut non autorisee"));
    }

    @Test
    @DisplayName("Changer statut - Statut invalide")
    void testChangerStatut_InvalidStatut() {
        Achat achat = createTestAchat("EN_PREPARATION");
        when(achatRepository.findById(1L)).thenReturn(Optional.of(achat));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> achatService.changerStatut(1L, "INEXISTANT"));

        assertTrue(exception.getMessage().contains("Statut invalide"));
    }

    // ========== Tests d'annulation par le client ==========

    @Test
    @DisplayName("Annuler commande client - Succes (statut EN_PREPARATION)")
    void testAnnulerCommandeClient_Success() {
        Achat achat = createTestAchat("EN_PREPARATION");
        Produit burger = createTestProduit(1L, "Classic Burger", new BigDecimal("450.00"), 48);

        DetailAchat detail = new DetailAchat();
        detail.setIdDetail(1L);
        detail.setAchat(achat);
        detail.setProduit(burger);
        detail.setQuantite(2);
        detail.setPrixUnitaire(new BigDecimal("450.00"));
        detail.setSousTotal(new BigDecimal("900.00"));

        when(achatRepository.findById(1L)).thenReturn(Optional.of(achat));
        when(detailAchatRepository.findByAchatIdAchat(1L)).thenReturn(List.of(detail));
        when(produitRepository.save(any(Produit.class))).thenAnswer(inv -> inv.getArgument(0));
        when(achatRepository.save(any(Achat.class))).thenAnswer(inv -> inv.getArgument(0));

        Achat result = achatService.annulerCommandeClient(1L, 1L);

        assertEquals("ANNULEE", result.getStatut());
    }

    @Test
    @DisplayName("Annuler commande client - Mauvais client")
    void testAnnulerCommandeClient_WrongClient() {
        Achat achat = createTestAchat("EN_PREPARATION");
        when(achatRepository.findById(1L)).thenReturn(Optional.of(achat));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> achatService.annulerCommandeClient(1L, 99L));

        assertTrue(exception.getMessage().contains("vos propres commandes"));
    }

    @Test
    @DisplayName("Annuler commande client - Statut non EN_PREPARATION")
    void testAnnulerCommandeClient_NotEnPreparation() {
        Achat achat = createTestAchat("PRETE");
        when(achatRepository.findById(1L)).thenReturn(Optional.of(achat));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> achatService.annulerCommandeClient(1L, 1L));

        assertTrue(exception.getMessage().contains("ne peut plus etre annulee"));
    }
}
