package com.fastfood.api.controller;

import com.fastfood.api.entity.Achat;
import com.fastfood.api.entity.Client;
import com.fastfood.api.service.AchatService;
import com.fastfood.api.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;
    private final AchatService achatService;

    public ClientController(ClientService clientService, AchatService achatService) {
        this.clientService = clientService;
        this.achatService = achatService;
    }

    // GET /api/clients
    @GetMapping
    public ResponseEntity<List<Client>> getAllClients() {
        return ResponseEntity.ok(clientService.getAllClients());
    }

    // GET /api/clients/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Client> getClientById(@PathVariable Long id) {
        return ResponseEntity.ok(clientService.getClientById(id));
    }

    // GET /api/clients/firebase/{uid}
    @GetMapping("/firebase/{uid}")
    public ResponseEntity<Client> getClientByFirebaseUid(@PathVariable String uid) {
        return ResponseEntity.ok(clientService.getClientByFirebaseUid(uid));
    }

    // POST /api/clients
    @PostMapping
    public ResponseEntity<Client> createClient(@Valid @RequestBody Client client) {
        Client created = clientService.createClient(client);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT /api/clients/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Client> updateClient(@PathVariable Long id, @Valid @RequestBody Client client) {
        return ResponseEntity.ok(clientService.updateClient(id, client));
    }

    // DELETE /api/clients/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClient(@PathVariable Long id) {
        clientService.deleteClient(id);
        return ResponseEntity.noContent().build();
    }

    // GET /api/clients/{id}/commandes
    @GetMapping("/{id}/commandes")
    public ResponseEntity<List<Achat>> getCommandesClient(@PathVariable Long id) {
        return ResponseEntity.ok(achatService.getAchatsByClient(id));
    }
}
