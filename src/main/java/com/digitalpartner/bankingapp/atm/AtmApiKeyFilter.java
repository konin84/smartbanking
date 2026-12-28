package com.digitalpartner.bankingapp.atm;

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
 * Authenticates atm-demo by its own key. It is separate from the
 * chequefraudalert key (InternalApiKeyFilter) because this one can move money.
 * The role only opens /api/v1/atm/**.
 *
 * Without ATM_API_KEY nobody gets the role, so those endpoints stay closed.
 */
@Component
public class AtmApiKeyFilter extends OncePerRequestFilter {

    public static final String HEADER = "X-Atm-Api-Key";
    public static final String ROLE = "ATM_SERVICE";

    private final byte[] expectedKey;

    // ATM_API_KEY is named explicitly because Spring only maps it to atm.api-key
    // when it is a real environment variable, not when it comes from .env.
    public AtmApiKeyFilter(@Value("${atm.api-key:${ATM_API_KEY:}}") String apiKey) {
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
                    "atm-demo", null, List.of(new SimpleGrantedAuthority("ROLE_" + ROLE))));
        }

        filterChain.doFilter(request, response);
    }
}
