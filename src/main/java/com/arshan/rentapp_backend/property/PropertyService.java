package com.arshan.rentapp_backend.property;
import com.arshan.rentapp_backend.exception.ConflictException;
import com.arshan.rentapp_backend.exception.ResourceNotFoundException;
import com.arshan.rentapp_backend.property.dto.CreatePropertyRequest;
import com.arshan.rentapp_backend.property.dto.DeactivatePropertyDto;
import com.arshan.rentapp_backend.property.dto.PropertyResponse;
import com.arshan.rentapp_backend.property.dto.UpdatePropertyRequest;
import com.arshan.rentapp_backend.property.mapper.PropertyMapper;
import com.arshan.rentapp_backend.security.CurrentUserService;
import com.arshan.rentapp_backend.society.Society;
import com.arshan.rentapp_backend.society.SocietyRepository;
import com.arshan.rentapp_backend.tenancy.TenancyRepository;
import com.arshan.rentapp_backend.tenancy.TenancyStatus;
import com.arshan.rentapp_backend.user.RentAppUser;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class PropertyService {
    private final PropertyRepository propertyRepository;
    private final SocietyRepository societyRepository;
    private final CurrentUserService currentUserService;
    private final TenancyRepository tenancyRepository;
    public PropertyService(PropertyRepository propertyRepository,
                           SocietyRepository societyRepository,
                            CurrentUserService currentUserService,
                           TenancyRepository tenancyRepository) {
     this.propertyRepository = propertyRepository;
     this.societyRepository = societyRepository;
     this.currentUserService = currentUserService;
     this.tenancyRepository = tenancyRepository;
    }

    public PropertyResponse createProperty(CreatePropertyRequest createPropertyRequest) {
        RentAppUser user = currentUserService.getCurrentOwner();
        Long society = createPropertyRequest.societyId();
        Optional<Society> checkSociety = societyRepository.findByIdAndOwnerAndIsActiveTrue(society, user);
        if(checkSociety.isEmpty()){
            throw new ResourceNotFoundException("Society or Owner details not found or inactive");
        }
        boolean isPropertyExists =
                propertyRepository.existsBySocietyIdAndPropertyNumber(createPropertyRequest.societyId(), createPropertyRequest.propertyNumber());
        if(isPropertyExists){
            throw new ConflictException("Property number already exists");
        }
        Property property = new Property();
        property.setSociety(checkSociety.get());
        property.setPropertyNumber(createPropertyRequest.propertyNumber());
        property.setPropertyType(createPropertyRequest.propertyType());
        property.setFloorNumber(createPropertyRequest.floorNumber());
        property.setisActive(true);

        Property savedProperty = propertyRepository.save(property);

        return PropertyMapper.createPropertyMappingToDto(savedProperty);
    }

    public List<PropertyResponse> getAllProperties() {
            RentAppUser user = currentUserService.getCurrentOwner();
            List<PropertyResponse> properties = propertyRepository
                    .findBySociety_OwnerAndIsActiveTrue(user)
                    .stream()
                    .map(PropertyMapper::createPropertyMappingToDto).toList();
            if(properties.isEmpty()){
                throw new ResourceNotFoundException("Properties not found");
            }
            return properties;
    }

    public PropertyResponse getPropertyById(long id) {
        RentAppUser user = currentUserService.getCurrentOwner();
        Property property = propertyRepository.findByIdAndSociety_OwnerAndSociety_IsActiveTrueAndIsActiveTrue(id, user);
        if(property == null){
            throw new ResourceNotFoundException("Property not found");
        }
        return PropertyMapper.createPropertyMappingToDto(property);
    }

    public PropertyResponse updateProperty(long id, UpdatePropertyRequest updatePropertyRequest) {
        RentAppUser user = currentUserService.getCurrentOwner();
        Property property = propertyRepository.findByIdAndSociety_OwnerAndSociety_IsActiveTrueAndIsActiveTrue(id , user);
        if(property == null){
            throw new ResourceNotFoundException("Property not found for update");
        }
        boolean propertyExists = propertyRepository.existsBySocietyIdAndPropertyNumberAndIdNot(
                property.getSociety().getId(),
                updatePropertyRequest.propertyNumber(),
                id);
        if (propertyExists){
            throw new ConflictException("Property number already exists");
        }
        property.setPropertyNumber(updatePropertyRequest.propertyNumber());
        property.setPropertyType(updatePropertyRequest.propertyType());
        property.setFloorNumber(updatePropertyRequest.floorNumber());
        property.setUpdatedAt(LocalDateTime.now());

        return PropertyMapper.createPropertyMappingToDto(propertyRepository.save(property));
    }

    public DeactivatePropertyDto deactivateProperty(long id){
        RentAppUser user = currentUserService.getCurrentOwner();
        Property getProperty = propertyRepository.findByIdAndSociety_OwnerAndSociety_IsActiveTrueAndIsActiveTrue(id, user);
        if(getProperty == null || getProperty.getisActive() == false ){
            throw new ResourceNotFoundException("Property not found");
        }
        if (tenancyRepository.existsByProperty_IdAndStatus(id, TenancyStatus.ACTIVE)) {
            throw new ConflictException("Close the active tenancy before deleting this property.");
        }

        getProperty.setisActive(false);
        propertyRepository.save(getProperty);
        return new DeactivatePropertyDto("Property Deleted Successfully");
    }

}
