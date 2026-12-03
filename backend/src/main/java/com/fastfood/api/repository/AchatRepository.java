package com.fastfood.api.repository;

import com.fastfood.api.entity.Achat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AchatRepository extends JpaRepository<Achat, Long> {

    List<Achat> findByClientIdClient(Long idClient);

    List<Achat> findByStatut(String statut);

    List<Achat> findByClientIdClientOrderByDateAchatDesc(Long idClient);

    List<Achat> findByDateAchatBetween(LocalDateTime debut, LocalDateTime fin);

    List<Achat> findAllByOrderByDateAchatDesc();
}
