package com.arshan.rentapp_backend.tenancy;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TenancyRepository extends JpaRepository<Tenancy, Long> {

    @EntityGraph(attributePaths = {"tenant", "property", "property.society"})
    List<Tenancy> findAllByOwner_IdOrderByStartDateDesc(Long ownerId);

    @EntityGraph(attributePaths = {"tenant", "property", "property.society"})
    List<Tenancy> findAllByOwner_IdAndStatusOrderByStartDateDesc(Long ownerId, TenancyStatus status);

    @EntityGraph(attributePaths = {"tenant", "property", "property.society"})
    List<Tenancy> findAllByTenant_User_IdOrderByStartDateDesc(Long userId);

    Optional<Tenancy> findByIdAndOwner_Id(Long id, Long ownerId);

    boolean existsByProperty_IdAndStatus(Long propertyId, TenancyStatus status);

    boolean existsByTenant_IdAndStatus(Long tenantId, TenancyStatus status);

    boolean existsByProperty_Society_IdAndStatus(Long societyId, TenancyStatus status);

    boolean existsByProperty_IdAndEndDateAfter(Long propertyId, LocalDate date);

    boolean existsByTenant_IdAndEndDateAfter(Long tenantId, LocalDate date);
}