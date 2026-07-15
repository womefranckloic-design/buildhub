package com.buildhub.backend.service;

import com.buildhub.backend.dto.auth.*;
import com.buildhub.backend.entity.Role;
import com.buildhub.backend.entity.Utilisateur;
import com.buildhub.backend.exception.BadRequestException;
import com.buildhub.backend.repository.RoleRepository;
import com.buildhub.backend.repository.UtilisateurRepository;
import com.buildhub.backend.security.CustomUserDetails;
import com.buildhub.backend.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthResponse register(RegisterRequest request) {
        if (utilisateurRepository.existsByEmail(request.email())) {
            throw new BadRequestException("Un compte existe deja avec cet email");
        }

        Role role = roleRepository.findByLibelle(request.role())
                .orElseGet(() -> roleRepository.save(Role.builder().libelle(request.role()).build()));

        Utilisateur utilisateur = Utilisateur.builder()
                .nom(request.nom())
                .prenom(request.prenom())
                .email(request.email())
                .motDePasse(passwordEncoder.encode(request.motDePasse()))
                .telephone(request.telephone())
                .role(role)
                .build();

        utilisateur = utilisateurRepository.save(utilisateur);

        String token = jwtService.generateToken(new CustomUserDetails(utilisateur));
        return new AuthResponse(token, toResponse(utilisateur));
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.motDePasse()));

        Utilisateur utilisateur = utilisateurRepository.findByEmail(request.email())
                .orElseThrow(() -> new BadRequestException("Utilisateur introuvable"));

        String token = jwtService.generateToken(new CustomUserDetails(utilisateur));
        return new AuthResponse(token, toResponse(utilisateur));
    }

    private UtilisateurResponse toResponse(Utilisateur u) {
        return new UtilisateurResponse(u.getId(), u.getNom(), u.getPrenom(), u.getEmail(),
                u.getTelephone(), u.getRole().getLibelle(), u.getStatut());
    }
}
