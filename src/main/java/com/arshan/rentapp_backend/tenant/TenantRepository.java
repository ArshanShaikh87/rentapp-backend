package com.arshan.rentapp_backend.tenant;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TenantRepository extends JpaRepository<TenantDetails, Long> {
    Optional<TenantDetails> findByUser_Id(Long userId);

    boolean existsByUser_Id(Long userId);

    List<TenantDetails> findAllByOwner_Id(Long ownerId);

    Optional<TenantDetails> findByIdAndOwner_Id(Long id, Long ownerId);

}
