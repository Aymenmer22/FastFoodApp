package com.fastfood.api.controller;

import com.fastfood.api.entity.Achat;
import com.fastfood.api.entity.Client;
import com.fastfood.api.entity.DetailAchat;
import com.fastfood.api.service.AchatService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.bean.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AchatController.class)
class AchatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AchatService achatService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGetAllAchats() throws Exception {
        Achat a1 = buildAchat(1L, "EN_PREPARATION");
        Achat a2 = buildAchat(2L, "PRETE");
        when(achatService.getAllAchats()).thenReturn(List.of(a1, a2));

        mockMvc.perform(get("/api/achats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].idAchat").value(1))
                .andExpect(jsonPath("$[0].statut").value("EN_PREPARATION"))
                .andExpect(jsonPath("$[1].idAchat").value(2))
                .andExpect(jsonPath("$[1].statut").value("PRETE"));
    }

    @Test
    void testGetAchatById() throws Exception {
        Achat achat = buildAchat(1L, "EN_PREPARATION");
        when(achatService.getAchatById(1L)).thenReturn(achat);

        mockMvc.perform(get("/api/achats/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idAchat").value(1))
                .andExpect(jsonPath("$.statut").value("EN_PREPARATION"))
                .andExpect(jsonPath("$.modeReception").value("LIVRAISON"))
                .andExpect(jsonPath("$.montantTotal").value(2500.00))
                .andExpect(jsonPath("$.client.nom").value("Dupont"));
    }

    @Test
    void testCreerCommande() throws Exception {
        Achat achat = buildAchat(1L, "EN_PREPARATION");
        when(achatService.creerCommande(any())).thenReturn(achat);

        String requestBody = """
                {
                  "idClient": 1,
                  "modeReception": "LIVRAISON",
                  "adresseLivraison": "12 Rue Test, Alger",
                  "details": [{"idProduit": 1, "quantite": 2}]
                }
                """;

        mockMvc.perform(post("/api/achats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idAchat").value(1))
                .andExpect(jsonPath("$.statut").value("EN_PREPARATION"));
    }

    @Test
    void testChangerStatut() throws Exception {
        Achat achat = buildAchat(1L, "PRETE");
        when(achatService.changerStatut(eq(1L), eq("PRETE"))).thenReturn(achat);

        String body = """
                {"statut": "PRETE"}
                """;

        mockMvc.perform(put("/api/achats/1/statut")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idAchat").value(1))
                .andExpect(jsonPath("$.statut").value("PRETE"));
    }

    @Test
    void testAnnulerCommande() throws Exception {
        Achat achat = buildAchat(1L, "ANNULEE");
        when(achatService.annulerCommandeClient(1L, 1L)).thenReturn(achat);

        mockMvc.perform(put("/api/achats/1/annuler")
                        .param("idClient", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idAchat").value(1))
                .andExpect(jsonPath("$.statut").value("ANNULEE"));
    }

    @Test
    void testGetDetailsAchat() throws Exception {
        when(achatService.getDetailsAchat(1L)).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/api/achats/1/details"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void testGetAchatsByStatut() throws Exception {
        Achat a1 = buildAchat(1L, "PRETE");
        Achat a2 = buildAchat(2L, "PRETE");
        when(achatService.getAchatsByStatut("PRETE")).thenReturn(List.of(a1, a2));

        mockMvc.perform(get("/api/achats/statut/PRETE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void testGetAchatsByClient() throws Exception {
        Achat achat = buildAchat(1L, "EN_PREPARATION");
        when(achatService.getAchatsByClient(1L)).thenReturn(List.of(achat));

        mockMvc.perform(get("/api/achats/client/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].idAchat").value(1));
    }

    private Achat buildAchat(Long id, String statut) {
        Client client = new Client();
        client.setIdClient(1L);
        client.setNom("Dupont");
        client.setPrenom("Jean");
        client.setEmail("jean.dupont@email.com");
        client.setFirebaseUid("firebase_uid_test_123");
        client.setTelephone("0555123456");
        client.setAdresse("10 Rue de la Paix, Alger");

        Achat achat = new Achat();
        achat.setIdAchat(id);
        achat.setClient(client);
        achat.setDateAchat(LocalDateTime.of(2026, 6, 15, 12, 30));
        achat.setMontantTotal(new BigDecimal("2500.00"));
        achat.setModeReception("LIVRAISON");
        achat.setAdresseLivraison("12 Rue Test, Alger");
        achat.setStatut(statut);
        achat.setModePaiement("A_LA_RECEPTION");
        achat.setDetails(new ArrayList<>());

        return achat;
    }
}
