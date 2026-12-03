package com.fastfood.api.service;

import com.fastfood.api.dto.StatistiquesDTO;
import com.fastfood.api.entity.Vente;
import com.fastfood.api.repository.AchatRepository;
import com.fastfood.api.repository.ClientRepository;
import com.fastfood.api.repository.ProduitRepository;
import com.fastfood.api.repository.VenteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class VenteService {

    private final VenteRepository venteRepository;
    private final AchatRepository achatRepository;
    private final ClientRepository clientRepository;
    private final ProduitRepository produitRepository;

    public VenteService(VenteRepository venteRepository,
                        AchatRepository achatRepository,
                        ClientRepository clientRepository,
                        ProduitRepository produitRepository) {
        this.venteRepository = venteRepository;
        this.achatRepository = achatRepository;
        this.clientRepository = clientRepository;
        this.produitRepository = produitRepository;
    }

    public List<Vente> getAllVentes() {
        return venteRepository.findAllByOrderByDateVenteDesc();
    }

    public Vente getVenteById(Long id) {
        return venteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vente non trouvee avec l'id : " + id));
    }

    public List<Vente> getVentesParPeriode(LocalDateTime debut, LocalDateTime fin) {
        return venteRepository.findByDateVenteBetween(debut, fin);
    }

    public Vente confirmerPaiement(Long idVente) {
        Vente vente = getVenteById(idVente);
        if ("PAYE".equals(vente.getStatutPaiement())) {
            throw new RuntimeException("Cette vente est deja marquee comme payee");
        }
        vente.setStatutPaiement("PAYE");
        return venteRepository.save(vente);
    }

    public StatistiquesDTO getStatistiques() {
        StatistiquesDTO stats = new StatistiquesDTO();

        stats.setNombreTotalCommandes(achatRepository.count());
        stats.setCommandesEnPreparation((long) achatRepository.findByStatut("EN_PREPARATION").size());
        stats.setCommandesPretes((long) achatRepository.findByStatut("PRETE").size());
        stats.setCommandesLivrees((long) achatRepository.findByStatut("LIVREE").size());
        stats.setCommandesAnnulees((long) achatRepository.findByStatut("ANNULEE").size());

        Long ventesPayees = venteRepository.compterVentesPayees();
        stats.setNombreVentesPayees(ventesPayees != null ? ventesPayees : 0L);

        BigDecimal ca = venteRepository.calculerChiffreAffairesTotal();
        stats.setChiffreAffairesTotal(ca != null ? ca : BigDecimal.ZERO);

        stats.setNombreClients(clientRepository.count());
        stats.setNombreProduits(produitRepository.count());
        stats.setProduitsStockFaible((long) produitRepository.findProduitsStockFaible(5).size());

        return stats;
    }

    public BigDecimal getChiffreAffairesParPeriode(LocalDateTime debut, LocalDateTime fin) {
        BigDecimal ca = venteRepository.calculerChiffreAffairesParPeriode(debut, fin);
        return ca != null ? ca : BigDecimal.ZERO;
    }
}
