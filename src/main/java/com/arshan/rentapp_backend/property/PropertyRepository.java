package com.arshan.rentapp_backend.property;

import com.arshan.rentapp_backend.user.RentAppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {

    boolean existsBySocietyIdAndPropertyNumber( Long societyId, String propertyNumber);
    List<Property> findBySociety_OwnerAndIsActiveTrue(RentAppUser owner);
    Property findByIdAndSociety_OwnerAndSociety_IsActiveTrueAndIsActiveTrue(Long propertyId, RentAppUser owner);

    boolean existsBySocietyIdAndPropertyNumberAndIdNot(Long societyId, String propertyNumber, Long id);
}
