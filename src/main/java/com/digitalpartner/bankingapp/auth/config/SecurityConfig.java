package com.digitalpartner.bankingapp.auth.config;

import java.util.Arrays;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.digitalpartner.bankingapp.auth.entity.BankUserRole;
import com.digitalpartner.bankingapp.auth.jwt.JwtFilter;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // This is what enables @PreAuthorize to work
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtFilter jwtFilter;
    private final InternalApiKeyFilter internalApiKeyFilter;
    private final AuthenticationProvider authenticationProvider;

    // Every role a person can have. The internal service role is deliberately
    // not one of them, so the shared key can't reach transfers or admin endpoints.
    private static final String[] USER_ROLES = Arrays.stream(BankUserRole.values())
            .map(Enum::name)
            .toArray(String[]::new);

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(auth -> auth
                // Public endpoints
                .requestMatchers(
                    "/api/v1/auth/login",
                    "/swagger-ui.html",
                    "/swagger-ui/**",
                    "/v3/api-docs/**",
                    "/error"
                ).permitAll()
                // Only an admin creates accounts: anyone could otherwise register
                // themselves with any role, ADMIN included.
                .requestMatchers(HttpMethod.POST, "/api/v1/auth/register").hasRole(BankUserRole.ADMIN.name())
                // Account and signature lookups used by chequefraudalert (with
                // its shared key) and by bank staff. They used to be public:
                // anyone could look up accounts and download client signatures.
                .requestMatchers(
                    "/signatures/**",
                    "/api/v1/accounts/*/client-signature",
                    "/api/v1/accounts/by-number/*",
                    "/api/v1/clients/by-account-number/*"
                ).hasAnyRole(InternalApiKeyFilter.ROLE, BankUserRole.ADMIN.name(), BankUserRole.BANK_OFFICER.name())
                // Read-only signature lookup — POST (upload) and DELETE on this
                // same path fall through to the user-only rule below.
                .requestMatchers(HttpMethod.GET, "/api/v1/clients/*/signature")
                    .hasAnyRole(InternalApiKeyFilter.ROLE, BankUserRole.ADMIN.name(), BankUserRole.BANK_OFFICER.name())
                // All other endpoints: a logged-in person, never the internal service
                .anyRequest().hasAnyRole(USER_ROLES)
            )
            .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authenticationProvider(authenticationProvider)
            .addFilterBefore(internalApiKeyFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
