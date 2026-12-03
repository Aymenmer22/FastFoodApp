package com.fastfood.api.service;

import com.fastfood.api.dto.AchatRequest;
import com.fastfood.api.dto.DetailAchatDTO;
import com.fastfood.api.entity.*;
import com.fastfood.api.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class AchatService {

    private static final Set<String> STATUTS_VALIDES = Set.of(
            "EN_PREPARATION", "PRETE", "LIVREE", "ANNULEE"
    );

    private final AchatRepository achatRepository;
    private final ClientRepository clientRepository;
    private final ProduitRepository produitRepository;
    private final DetailAchatRepository detailAchatRepository;
    private final VenteRepository venteRepository;

    public AchatService(AchatRepository achatRepository,
                        ClientRepository clientRepository,
                        ProduitRepository produitRepository,
                        DetailAchatRepository detailAchatRepository,
                        VenteRepository venteRepository) {
        this.achatRepository = achatRepository;
        this.clientRepository = clientRepository;
        this.produitRepository = produitRepository;
        this.detailAchatRepository = detailAchatRepository;
        this.venteRepository = venteRepository;
    }

    public List<Achat> getAllAchats() {
        return achatRepository.findAllByOrderByDateAchatDesc();
    }

    public Achat getAchatById(Long id) {
        return achatRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Commande non trouvee avec l'id : " + id));
    }

    public List<Achat> getAchatsByClient(Long idClient) {
        return achatRepository.findByClientIdClientOrderByDateAchatDesc(idClient);
    }

    public List<Achat> getAchatsByStatut(String statut) {
        return achatRepository.findByStatut(statut);
    }

    public List<DetailAchat> getDetailsAchat(Long idAchat) {
        return detailAchatRepository.findByAchatIdAchat(idAchat);
    }

    /**
     * Creation d'une commande complete :
     * 1. Verifier que le client existe
     * 2. Verifier la disponibilite et le stock de chaque produit
     * 3. Creer l'achat et les details
     * 4. Decrementer les stocks
     * 5. Calculer le montant total
     */
    public Achat creerCommande(AchatRequest request) {
        Client client = clientRepository.findById(request.getIdClient())
                .orElseThrow(() -> new RuntimeException("Client non trouve avec l'id : " + request.getIdClient()));

        if ("LIVRAISON".equals(request.getModeReception())
                && (request.getAdresseLivraison() == null || request.getAdresseLivraison().isBlank())) {
            throw new RuntimeException("L'adresse de livraison est obligatoire pour une livraison");
        }

        Achat achat = new Achat();
        achat.setClient(client);
        achat.setModeReception(request.getModeReception());
        achat.setAdresseLivraison(request.getAdresseLivraison());
        achat.setStatut("EN_PREPARATION");
        achat.setModePaiement("A_LA_RECEPTION");
        achat = achatRepository.save(achat);

        BigDecimal montantTotal = BigDecimal.ZERO;
        List<DetailAchat> details = new ArrayList<>();

        for (DetailAchatDTO detailDTO : request.getDetails()) {
            Produit produit = produitRepository.findById(detailDTO.getIdProduit())
                    .orElseThrow(() -> new RuntimeException(
                            "Produit non trouve avec l'id : " + detailDTO.getIdProduit()));

            if (!produit.getDisponibilite()) {
                throw new RuntimeException("Le produit '" + produit.getNomProduit() + "' n'est pas disponible");
            }

            if (produit.getQuantiteStock() < detailDTO.getQuantite()) {
                throw new RuntimeException("Stock insuffisant pour '" + produit.getNomProduit()
                        + "' (disponible: " + produit.getQuantiteStock()
                        + ", demande: " + detailDTO.getQuantite() + ")");
            }

            DetailAchat detail = new DetailAchat();
            detail.setAchat(achat);
            detail.setProduit(produit);
            detail.setQuantite(detailDTO.getQuantite());
            detail.setPrixUnitaire(produit.getPrix());
            detail.setSousTotal(produit.getPrix().multiply(BigDecimal.valueOf(detailDTO.getQuantite())));
            details.add(detailAchatRepository.save(detail));

            produit.setQuantiteStock(produit.getQuantiteStock() - detailDTO.getQuantite());
            produitRepository.save(produit);

            montantTotal = montantTotal.add(detail.getSousTotal());
        }

        achat.setMontantTotal(montantTotal);
        achat.setDetails(details);
        return achatRepository.save(achat);
    }

    /**
     * Changement de statut avec validation des transitions autorisees :
     * EN_PREPARATION -> PRETE, ANNULEE
     * PRETE -> LIVREE, ANNULEE
     * LIVREE -> (aucun changement possible)
     * ANNULEE -> (aucun changement possible)
     */
    public Achat changerStatut(Long idAchat, String nouveauStatut) {
        Achat achat = getAchatById(idAchat);
        String statutActuel = achat.getStatut();

        if (!STATUTS_VALIDES.contains(nouveauStatut)) {
            throw new RuntimeException("Statut invalide : " + nouveauStatut);
        }

        validerTransition(statutActuel, nouveauStatut);

        if ("ANNULEE".equals(nouveauStatut)) {
            restaurerStock(achat);
        }

        achat.setStatut(nouveauStatut);
        achat = achatRepository.save(achat);

        if ("LIVREE".equals(nouveauStatut)) {
            creerVenteAutomatique(achat);
        }

        return achat;
    }

    private void validerTransition(String statutActuel, String nouveauStatut) {
        boolean transitionValide = switch (statutActuel) {
            case "EN_PREPARATION" -> "PRETE".equals(nouveauStatut) || "ANNULEE".equals(nouveauStatut);
            case "PRETE" -> "LIVREE".equals(nouveauStatut) || "ANNULEE".equals(nouveauStatut);
            default -> false;
        };

        if (!transitionValide) {
            throw new RuntimeException("Transition de statut non autorisee : "
                    + statutActuel + " -> " + nouveauStatut);
        }
    }

    private void restaurerStock(Achat achat) {
        List<DetailAchat> details = detailAchatRepository.findByAchatIdAchat(achat.getIdAchat());
        for (DetailAchat detail : details) {
            Produit produit = detail.getProduit();
            produit.setQuantiteStock(produit.getQuantiteStock() + detail.getQuantite());
            produitRepository.save(produit);
        }
    }

    private void creerVenteAutomatique(Achat achat) {
        if (venteRepository.findByAchatIdAchat(achat.getIdAchat()).isPresent()) {
            return;
        }
        Vente vente = new Vente();
        vente.setAchat(achat);
        vente.setMontantTotal(achat.getMontantTotal());
        vente.setStatutPaiement("EN_ATTENTE");
        venteRepository.save(vente);
    }

    /**
     * Annulation par le client : uniquement si EN_PREPARATION
     */
    public Achat annulerCommandeClient(Long idAchat, Long idClient) {
        Achat achat = getAchatById(idAchat);
        if (!achat.getClient().getIdClient().equals(idClient)) {
            throw new RuntimeException("Vous ne pouvez annuler que vos propres commandes");
        }
        if (!"EN_PREPARATION".equals(achat.getStatut())) {
            throw new RuntimeException("Cette commande ne peut plus etre annulee (statut actuel : " + achat.getStatut() + ")");
        }
        return changerStatut(idAchat, "ANNULEE");
    }
}
