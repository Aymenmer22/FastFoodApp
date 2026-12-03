package com.fastfood.api.repository;

import com.fastfood.api.entity.Vente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface VenteRepository extends JpaRepository<Vente, Long> {

    Optional<Vente> findByAchatIdAchat(Long idAchat);

    List<Vente> findByDateVenteBetween(LocalDateTime debut, LocalDateTime fin);

    List<Vente> findByStatutPaiement(String statutPaiement);

    List<Vente> findAllByOrderByDateVenteDesc();

    @Query("SELECT SUM(v.montantTotal) FROM Vente v WHERE v.statutPaiement = 'PAYE'")
    BigDecimal calculerChiffreAffairesTotal();

    @Query("SELECT SUM(v.montantTotal) FROM Vente v WHERE v.statutPaiement = 'PAYE' AND v.dateVente BETWEEN :debut AND :fin")
    BigDecimal calculerChiffreAffairesParPeriode(LocalDateTime debut, LocalDateTime fin);

    @Query("SELECT COUNT(v) FROM Vente v WHERE v.statutPaiement = 'PAYE'")
    Long compterVentesPayees();
}
