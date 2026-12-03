package com.fastfood.api.repository;

import com.fastfood.api.entity.DetailAchat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DetailAchatRepository extends JpaRepository<DetailAchat, Long> {

    List<DetailAchat> findByAchatIdAchat(Long idAchat);
}
