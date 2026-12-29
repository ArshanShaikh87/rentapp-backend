package com.arshan.rentapp_backend.tenancy;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface TenancyRepository extends JpaRepository<Tenancy, Long> {
    List<Tenancy> findAllByOwner_Id(Long ownerId);

    List<Tenancy> findAllByOwner_IdAndStatus(Long ownerId, TenancyStatus status);

    boolean existsByProperty_IdAndStatus(Long propertyId, TenancyStatus status);

    boolean existsByTenant_IdAndStatus(Long tenantId, TenancyStatus status);

}
