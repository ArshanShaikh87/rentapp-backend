package com.arshan.rentapp_backend.security;

import com.arshan.rentapp_backend.user.RentAppUser;
import com.arshan.rentapp_backend.user.UserRole;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    // Authentication method for Owner
    public RentAppUser getCurrentUser() throws AccessDeniedException {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if(authentication == null ||
                !authentication.isAuthenticated() ||
                !(authentication.getPrincipal() instanceof RentAppUserDetails rentAppUserDetails)){
            throw new AccessDeniedException("User is not authenticated");
        }
        RentAppUser user = rentAppUserDetails.getUser();
        return user;
    }

    public RentAppUser getCurrentOwner(){
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated()||
                !(authentication.getPrincipal() instanceof RentAppUserDetails rentAppUserDetails)) {
            throw new AccessDeniedException("User is not authenticated");
        }

        RentAppUser user = rentAppUserDetails.getUser();
        if (user.getRole() != UserRole.OWNER){
            throw new AccessDeniedException("Only owners can perform this operation");
        }

        return user;
    }

    public RentAppUser getCurrentTenant() {

        RentAppUser user = getCurrentUser();

        if (user.getRole() != UserRole.TENANT) {
            throw new AccessDeniedException(
                    "Only tenants can perform this operation"
            );
        }

        return user;
    }
}
