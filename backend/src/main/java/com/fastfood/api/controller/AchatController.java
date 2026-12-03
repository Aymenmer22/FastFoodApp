package com.fastfood.api.controller;

import com.fastfood.api.dto.AchatRequest;
import com.fastfood.api.entity.Achat;
import com.fastfood.api.entity.DetailAchat;
import com.fastfood.api.service.AchatService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/achats")
public class AchatController {

    private final AchatService achatService;

    public AchatController(AchatService achatService) {
        this.achatService = achatService;
    }

    // GET /api/achats - Toutes les commandes (admin)
    @GetMapping
    public ResponseEntity<List<Achat>> getAllAchats() {
        return ResponseEntity.ok(achatService.getAllAchats());
    }

    // GET /api/achats/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Achat> getAchatById(@PathVariable Long id) {
        return ResponseEntity.ok(achatService.getAchatById(id));
    }

    // GET /api/achats/{id}/details
    @GetMapping("/{id}/details")
    public ResponseEntity<List<DetailAchat>> getDetailsAchat(@PathVariable Long id) {
        return ResponseEntity.ok(achatService.getDetailsAchat(id));
    }

    // GET /api/achats/statut/{statut}
    @GetMapping("/statut/{statut}")
    public ResponseEntity<List<Achat>> getAchatsByStatut(@PathVariable String statut) {
        return ResponseEntity.ok(achatService.getAchatsByStatut(statut));
    }

    // GET /api/achats/client/{idClient}
    @GetMapping("/client/{idClient}")
    public ResponseEntity<List<Achat>> getAchatsByClient(@PathVariable Long idClient) {
        return ResponseEntity.ok(achatService.getAchatsByClient(idClient));
    }

    // POST /api/achats - Creer une commande
    @PostMapping
    public ResponseEntity<Achat> creerCommande(@Valid @RequestBody AchatRequest request) {
        Achat achat = achatService.creerCommande(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(achat);
    }

    // PUT /api/achats/{id}/statut - Changer le statut (admin)
    @PutMapping("/{id}/statut")
    public ResponseEntity<Achat> changerStatut(@PathVariable Long id,
                                                @RequestBody Map<String, String> body) {
        String statut = body.get("statut");
        if (statut == null || statut.isBlank()) {
            throw new RuntimeException("Le champ 'statut' est obligatoire");
        }
        return ResponseEntity.ok(achatService.changerStatut(id, statut));
    }

    // PUT /api/achats/{id}/annuler?idClient=... - Annulation par le client
    @PutMapping("/{id}/annuler")
    public ResponseEntity<Achat> annulerCommandeClient(@PathVariable Long id,
                                                        @RequestParam Long idClient) {
        return ResponseEntity.ok(achatService.annulerCommandeClient(id, idClient));
    }
}
