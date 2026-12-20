package com.arshan.rentapp_backend.security;

import com.arshan.rentapp_backend.user.UserRole;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class FirstLoginPasswordFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // Allow CORS preflight requests
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null
                && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof RentAppUserDetails userDetails) {

            boolean isTenant =
                    userDetails.getUser().getRole() == UserRole.TENANT;

            boolean mustChangePassword =
                    Boolean.TRUE.equals(
                            userDetails.getUser().getMustChangePassword()
                    );

            String requestUri = request.getServletPath();
            String method = request.getMethod();

            boolean allowedEndpoint =
                    ("POST".equals(method)
                            && (requestUri.equals("/api/v1/auth/change-password")
                            || requestUri.equals("/api/v1/auth/logout")))
                            || ("GET".equals(method)
                            && (requestUri.equals("/api/v1/auth/csrf")
                            || requestUri.equals("/api/v1/auth/me")));

            if (isTenant && mustChangePassword && !allowedEndpoint) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("text/plain;charset=UTF-8");
                response.getWriter().write("Please set a new password to continue.");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}