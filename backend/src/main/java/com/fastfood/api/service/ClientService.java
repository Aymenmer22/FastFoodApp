package com.fastfood.api.service;

import com.fastfood.api.entity.Client;
import com.fastfood.api.repository.ClientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }

    public Client getClientById(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client non trouve avec l'id : " + id));
    }

    public Client getClientByFirebaseUid(String firebaseUid) {
        return clientRepository.findByFirebaseUid(firebaseUid)
                .orElseThrow(() -> new RuntimeException("Client non trouve avec le Firebase UID : " + firebaseUid));
    }

    public Client createClient(Client client) {
        if (clientRepository.existsByEmail(client.getEmail())) {
            throw new RuntimeException("Un client avec cet email existe deja");
        }
        if (clientRepository.existsByFirebaseUid(client.getFirebaseUid())) {
            throw new RuntimeException("Un client avec ce Firebase UID existe deja");
        }
        return clientRepository.save(client);
    }

    public Client updateClient(Long id, Client clientDetails) {
        Client client = getClientById(id);
        client.setNom(clientDetails.getNom());
        client.setPrenom(clientDetails.getPrenom());
        client.setTelephone(clientDetails.getTelephone());
        client.setAdresse(clientDetails.getAdresse());
        return clientRepository.save(client);
    }

    public void deleteClient(Long id) {
        Client client = getClientById(id);
        clientRepository.delete(client);
    }
}
