package com.esmt.researchplatform.controller;

import com.esmt.researchplatform.dto.LoginRequest;
import com.esmt.researchplatform.dto.LoginResponse;
import com.esmt.researchplatform.model.User;
import com.esmt.researchplatform.repository.UserRepository;
import com.esmt.researchplatform.security.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentification")
public class AuthController {

    private final AuthenticationManager authManager;
    private final JwtService            jwtService;
    private final UserRepository        userRepository;

    public AuthController(AuthenticationManager authManager,
                          JwtService jwtService,
                          UserRepository userRepository) {
        this.authManager    = authManager;
        this.jwtService     = jwtService;
        this.userRepository = userRepository;
    }

    @PostMapping("/login")
    @Operation(summary = "Connexion par username/password")
    public LoginResponse login(@RequestBody LoginRequest req) {
        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        req.username(), req.password()));

        User user = userRepository.findByUsername(req.username())
                .orElseThrow(() ->
                        new RuntimeException("Utilisateur introuvable"));

        return new LoginResponse(
                jwtService.generateToken(user),
                user.getUsername(),
                user.getEmail(),
                user.getRole() != null ? user.getRole().getName() : null
        );
    }
}