package com.digitalpartner.bankingapp.auth.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Authenticates chequefraudalert (Django), which calls the account and
 * signature lookups with a shared key instead of a user's JWT. The resulting
 * principal only has ROLE_INTERNAL_SERVICE, which SecurityConfig accepts on
 * those lookups and nowhere else.
 *
 * Without internal.api-key (env INTERNAL_API_KEY) nobody gets this role, so
 * the lookups stay closed rather than open.
 */
@Component
public class InternalApiKeyFilter extends OncePerRequestFilter {

    public static final String HEADER = "X-Internal-Api-Key";
    public static final String ROLE = "INTERNAL_SERVICE";

    private final byte[] expectedKey;

    public InternalApiKeyFilter(@Value("${internal.api-key:}") String apiKey) {
        this.expectedKey = apiKey.isBlank() ? null : apiKey.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String providedKey = request.getHeader(HEADER);
        if (expectedKey != null
                && providedKey != null
                && SecurityContextHolder.getContext().getAuthentication() == null
                // Constant time, so the key can't be guessed one character at a time.
                && MessageDigest.isEqual(expectedKey, providedKey.getBytes(StandardCharsets.UTF_8))) {
            SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                    "chequefraudalert", null, List.of(new SimpleGrantedAuthority("ROLE_" + ROLE))));
        }

        filterChain.doFilter(request, response);
    }
}
