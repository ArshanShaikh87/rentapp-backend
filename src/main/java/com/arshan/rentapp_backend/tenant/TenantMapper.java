
package com.arshan.rentapp_backend.tenant;

import com.arshan.rentapp_backend.tenant.dto.CreateTenantRequestDto;
import com.arshan.rentapp_backend.tenant.dto.CreateTenantResponseDto;
import com.arshan.rentapp_backend.tenant.dto.GetTenantResponseDto;
import com.arshan.rentapp_backend.tenant.dto.UpdateTenantRequestDto;
import com.arshan.rentapp_backend.user.RentAppUser;
import org.springframework.stereotype.Component;

@Component
public class TenantMapper {

    public TenantDetails toTenantDetails(
            CreateTenantRequestDto request,
            RentAppUser user,
            RentAppUser owner) {

        TenantDetails tenant = new TenantDetails();

        tenant.setUser(user);
        tenant.setOwner(owner);
        tenant.setFullName(request.fullName().trim());
        tenant.setEmail(request.email().trim().toLowerCase());
        tenant.setPhoneNo(request.phoneNo().trim());

        tenant.setEmergencyContactName(
                request.emergencyContactName());

        tenant.setEmergencyContactRelationship(
                request.emergencyContactRelationship());

        tenant.setEmergencyContactPhone(
                request.emergencyContactPhone());

        return tenant;
    }

    public CreateTenantResponseDto toCreateTenantResponse(
            TenantDetails tenant,
            String loginId,
            String temporaryPassword) {

        return new CreateTenantResponseDto(
                tenant.getId(),
                tenant.getFullName(),
                loginId,
                temporaryPassword,
                "Tenant created successfully"
        );
    }

    public GetTenantResponseDto toGetTenantResponse(TenantDetails tenant) {

        return new GetTenantResponseDto(
                tenant.getId(),
                tenant.getFullName(),
                tenant.getEmail(),
                tenant.getPhoneNo(),
                tenant.getUser().getIsActive(),
                tenant.getEmergencyContactName(),
                tenant.getEmergencyContactRelationship(),
                tenant.getEmergencyContactPhone()
        );
    }

    public void updateTenantDetails(
            TenantDetails tenant,
            UpdateTenantRequestDto request) {

        tenant.setFullName(request.fullName().trim());
        tenant.setPhoneNo(request.phoneNo().trim());

        tenant.setEmergencyContactName(request.emergencyContactName());
        tenant.setEmergencyContactRelationship(
                request.emergencyContactRelationship());
        tenant.setEmergencyContactPhone(request.emergencyContactPhone());
    }
}
