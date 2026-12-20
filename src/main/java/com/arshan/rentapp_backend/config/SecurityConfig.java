package com.arshan.rentapp_backend.config;

import com.arshan.rentapp_backend.security.CustomUserDetailsService;
import com.arshan.rentapp_backend.security.FirstLoginPasswordFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;


@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   SecurityContextRepository securityContextRepository,
                                                    DaoAuthenticationProvider daoAuthenticationProvider) throws Exception {
        http.authorizeHttpRequests(auth ->
                auth.requestMatchers(HttpMethod.POST, "/api/v1/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/auth/csrf").permitAll()
                        .anyRequest().authenticated());


        http.sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED));

        http.csrf(csrf -> csrf.spa());

        http.exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, e) ->
                        writeError(response, 401, "Please log in to continue."))
                .accessDeniedHandler((request, response, e) -> {
                    if (e instanceof org.springframework.security.web.csrf.CsrfException) {
                        writeError(response, 403, "Your session has expired. Please refresh the page and try again.");
                    } else {
                        writeError(response, 403, "You don't have permission to do this.");
                    }
                }));

        http.cors(Customizer.withDefaults());

        http.securityContext(securityContext ->
                securityContext.securityContextRepository(securityContextRepository));

        http.authenticationProvider(daoAuthenticationProvider);

        http.logout(logout ->
                logout
                        .logoutUrl("/api/v1/auth/logout")
                        .clearAuthentication(true)
                        .invalidateHttpSession(true)
                        .logoutSuccessHandler((request, response, authentication) -> {
                            response.setStatus(HttpServletResponse.SC_OK);
                        })
        );

        http.addFilterBefore(
                new FirstLoginPasswordFilter(),
                AuthorizationFilter.class
        );

        return http.build();
    }
    @Bean
    public DaoAuthenticationProvider getDaoAuthenticationProvider(
            CustomUserDetailsService customUserDetailsService,
            PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(customUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration){
       return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityContextRepository getSecurityContextRepository(){
        return new HttpSessionSecurityContextRepository();
    }

    private static void writeError(HttpServletResponse response, int status, String message)
            throws java.io.IOException {
        response.setStatus(status);
        response.setContentType("text/plain;charset=UTF-8");
        response.getWriter().write(message);
    }
}
