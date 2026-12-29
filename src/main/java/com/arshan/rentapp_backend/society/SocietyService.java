package com.arshan.rentapp_backend.society;

import com.arshan.rentapp_backend.exception.ConflictException;
import com.arshan.rentapp_backend.exception.ResourceNotFoundException;
import com.arshan.rentapp_backend.security.CurrentUserService;
import com.arshan.rentapp_backend.society.dto.CreateSocietyRequest;
import com.arshan.rentapp_backend.society.dto.DeleteSocietyResponse;
import com.arshan.rentapp_backend.society.dto.CreateSocietyResponse;
import com.arshan.rentapp_backend.society.dto.UpdateSocietyRequest;
import com.arshan.rentapp_backend.tenancy.TenancyRepository;
import com.arshan.rentapp_backend.tenancy.TenancyStatus;
import com.arshan.rentapp_backend.user.RentAppUser;
import org.springframework.stereotype.Service;
import org.springframework.security.access.AccessDeniedException;
import java.util.List;
import java.util.Optional;

@Service
public class SocietyService {

    private final SocietyRepository societyRepository;
    private final CurrentUserService currentUserService;
    private final TenancyRepository tenancyRepository;
    public SocietyService(SocietyRepository societyRepository, CurrentUserService currentUserService, TenancyRepository tenancyRepository) {
        this.societyRepository = societyRepository;
        this.currentUserService = currentUserService;
        this.tenancyRepository = tenancyRepository;
    }
    // Endpoint : POST /api/v1/societies
    public CreateSocietyResponse createSociety(
            CreateSocietyRequest createSocietyRequest) throws AccessDeniedException {

        RentAppUser user = currentUserService.getCurrentOwner();

        Society society = new Society();
        society.setOwner(user);
        society.setName(createSocietyRequest.name());
        society.setAddress(createSocietyRequest.address());
        society.setCity(createSocietyRequest.city());
        society.setState(createSocietyRequest.state());
        society.setPincode(createSocietyRequest.pincode());
        society.setIsActive(true);

        Society savedSociety = societyRepository.save(society);

        return mapToSocietyResponse(savedSociety);
    }


    //Mapper method
    private CreateSocietyResponse mapToSocietyResponse(Society society){
        return new CreateSocietyResponse(
                society.getId(),
                society.getName(),
                society.getAddress(),
                society.getCity(),
                society.getState(),
                society.getPincode(),
                society.getIsActive()
        );
    }

    // Endpoint : GET /api/v1/societies
    public List<CreateSocietyResponse> getAllSocieties(){
            RentAppUser user = currentUserService.getCurrentOwner();
            List<Society> societies = societyRepository.findByOwnerAndIsActiveTrue(user);
            List<CreateSocietyResponse> societyResp = societies.stream().map(
                    this :: mapToSocietyResponse).toList();
            return societyResp;
    }

    //Endpoint : GET /api/v1/societies/{id}
    public CreateSocietyResponse getSociety(long id){
        RentAppUser user = currentUserService.getCurrentOwner();
        Optional<Society> society = societyRepository.findByIdAndOwnerAndIsActiveTrue(id , user);
        if(society.isPresent()){
            return mapToSocietyResponse(society.get());
        }
        else {
            throw new ResourceNotFoundException("Society Not Found");
        }
    }

    //Endpoint : PUT /api/v1/societies/{id}
    public CreateSocietyResponse updateSociety(long id , UpdateSocietyRequest updateSocietyRequest){
        RentAppUser user = currentUserService.getCurrentOwner();
        Optional<Society> existingSociety = societyRepository.findByIdAndOwnerAndIsActiveTrue(id , user);
        if(existingSociety.isEmpty()){
            throw new ResourceNotFoundException("Society Not Found");
        }
        Society society = existingSociety.get();
        society.setName(updateSocietyRequest.name());
        society.setAddress(updateSocietyRequest.address());
        society.setCity(updateSocietyRequest.city());
        society.setState(updateSocietyRequest.state());
        society.setPincode(updateSocietyRequest.pincode());
        return  mapToSocietyResponse(societyRepository.save(society));
    }

    //EndPoint : PATCH  /api/v1/societies/{id}/deactivate
    public DeleteSocietyResponse softDeleteSociety(long id){
        RentAppUser user = currentUserService.getCurrentOwner();
        Optional<Society> existingSociety = societyRepository.findByIdAndOwnerAndIsActiveTrue(id, user);
        if(existingSociety.isEmpty()){
            throw new ResourceNotFoundException("Society not found or inactive");
        }
        Society society = existingSociety.get();
        if (tenancyRepository.existsByProperty_Society_IdAndStatus(id, TenancyStatus.ACTIVE)) {
            throw new ConflictException("Close all active tenancies before deleting this society.");
        }
        society.setIsActive(false);
        societyRepository.save(society);
        return new DeleteSocietyResponse("Society Deleted Successfully");
    }



}
