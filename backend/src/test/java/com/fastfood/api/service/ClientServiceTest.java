package com.fastfood.api.service;

import com.fastfood.api.entity.Client;
import com.fastfood.api.repository.ClientRepository;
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
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private ClientService clientService;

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

    @Test
    @DisplayName("Recuperer tous les clients")
    void testGetAllClients() {
        Client client1 = createTestClient();
        Client client2 = createTestClient();
        client2.setIdClient(2L);
        client2.setEmail("autre@email.com");

        when(clientRepository.findAll()).thenReturn(Arrays.asList(client1, client2));

        List<Client> result = clientService.getAllClients();

        assertEquals(2, result.size());
        verify(clientRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Recuperer un client par ID - Trouve")
    void testGetClientById_Found() {
        Client client = createTestClient();
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));

        Client result = clientService.getClientById(1L);

        assertNotNull(result);
        assertEquals("Dupont", result.getNom());
        assertEquals("Jean", result.getPrenom());
        verify(clientRepository).findById(1L);
    }

    @Test
    @DisplayName("Recuperer un client par ID - Non trouve")
    void testGetClientById_NotFound() {
        when(clientRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> clientService.getClientById(99L));

        assertTrue(exception.getMessage().contains("Client non trouve"));
    }

    @Test
    @DisplayName("Recuperer un client par Firebase UID - Trouve")
    void testGetClientByFirebaseUid_Found() {
        Client client = createTestClient();
        when(clientRepository.findByFirebaseUid("firebase_uid_123"))
                .thenReturn(Optional.of(client));

        Client result = clientService.getClientByFirebaseUid("firebase_uid_123");

        assertNotNull(result);
        assertEquals("firebase_uid_123", result.getFirebaseUid());
    }

    @Test
    @DisplayName("Creer un client - Succes")
    void testCreateClient_Success() {
        Client client = createTestClient();
        client.setIdClient(null);

        when(clientRepository.existsByEmail("jean.dupont@email.com")).thenReturn(false);
        when(clientRepository.existsByFirebaseUid("firebase_uid_123")).thenReturn(false);
        when(clientRepository.save(any(Client.class))).thenReturn(createTestClient());

        Client result = clientService.createClient(client);

        assertNotNull(result);
        assertNotNull(result.getIdClient());
        assertEquals("Dupont", result.getNom());
        verify(clientRepository).save(any(Client.class));
    }

    @Test
    @DisplayName("Creer un client - Email deja existant")
    void testCreateClient_EmailExists() {
        Client client = createTestClient();
        when(clientRepository.existsByEmail("jean.dupont@email.com")).thenReturn(true);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> clientService.createClient(client));

        assertTrue(exception.getMessage().contains("email existe deja"));
        verify(clientRepository, never()).save(any(Client.class));
    }

    @Test
    @DisplayName("Mettre a jour un client - Succes")
    void testUpdateClient_Success() {
        Client existingClient = createTestClient();
        Client updatedDetails = new Client();
        updatedDetails.setNom("Martin");
        updatedDetails.setPrenom("Pierre");
        updatedDetails.setTelephone("0698765432");
        updatedDetails.setAdresse("5 Avenue des Champs");

        when(clientRepository.findById(1L)).thenReturn(Optional.of(existingClient));
        when(clientRepository.save(any(Client.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Client result = clientService.updateClient(1L, updatedDetails);

        assertEquals("Martin", result.getNom());
        assertEquals("Pierre", result.getPrenom());
        assertEquals("0698765432", result.getTelephone());
        assertEquals("5 Avenue des Champs", result.getAdresse());
        verify(clientRepository).save(existingClient);
    }
}
