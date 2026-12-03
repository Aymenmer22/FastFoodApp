package com.fastfood.api.repository;

import com.fastfood.api.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {

    Optional<Client> findByFirebaseUid(String firebaseUid);

    Optional<Client> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByFirebaseUid(String firebaseUid);
}
