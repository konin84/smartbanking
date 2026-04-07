package com.digitalpartner.bankingapp.auth.services;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.digitalpartner.bankingapp.auth.dto.AuthenticationRequest;
import com.digitalpartner.bankingapp.auth.dto.AuthenticationResponse;
import com.digitalpartner.bankingapp.auth.dto.UserCreationDto;
import com.digitalpartner.bankingapp.auth.entity.BankUser;
import com.digitalpartner.bankingapp.auth.entity.BankUserRole;
import com.digitalpartner.bankingapp.auth.jwt.JwtService;
import com.digitalpartner.bankingapp.auth.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    // 🔐 Login
    public AuthenticationResponse login(AuthenticationRequest req) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(req.email(), req.password())
        );

        BankUser user = userRepository.findByEmail(req.email())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        String token = jwtService.generateToken(user);

        return new AuthenticationResponse(
                token,
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }

    // 🆕 Register user with role
    public AuthenticationResponse registerUser(UserCreationDto dto, BankUserRole role) {
        if (userRepository.existsByEmail(dto.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }

        BankUser user = new BankUser() {
            private static final long serialVersionUID = 1L;
            @Override
            public BankUserRole getRole() {
                return role;
            }
        };

        user.setName(dto.name());
        user.setEmail(dto.email());
        user.setTelephone(dto.telephone());
        user.setGender(dto.gender());
        user.setPassword(passwordEncoder.encode(dto.password()));

        BankUser savedUser = userRepository.save(user);
        String token = jwtService.generateToken(savedUser);

        return new AuthenticationResponse(
                token,
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole()
        );
    }

    // Get currently logged-in user
    public BankUser getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }
}
