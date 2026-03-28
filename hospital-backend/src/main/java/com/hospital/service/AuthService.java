package com.hospital.service;

import com.hospital.dto.auth.AuthResponse;
import com.hospital.dto.auth.CurrentUserResponse;
import com.hospital.dto.auth.LoginRequest;
import com.hospital.dto.auth.RegisterRequest;
import com.hospital.entity.AppUser;
import com.hospital.exception.BusinessRuleException;
import com.hospital.exception.DuplicateResourceException;
import com.hospital.repository.AppUserRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.security.HospitalUserDetails;
import com.hospital.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final DoctorRepository doctorRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (request.getRole() == AppUser.Role.ADMIN) {
            throw new BusinessRuleException("Cannot self-register as ADMIN");
        }
        if (appUserRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username already taken");
        }
        if (appUserRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered");
        }
        AppUser user = AppUser.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .enabled(true)
                .build();
        if (request.getRole() == AppUser.Role.DOCTOR) {
            if (request.getDoctorId() == null) {
                throw new BusinessRuleException("doctorId is required for DOCTOR role");
            }
            var doctor = doctorRepository.findById(request.getDoctorId())
                    .orElseThrow(() -> new BusinessRuleException("Doctor not found for linking"));
            if (appUserRepository.existsByDoctor_Id(doctor.getId())) {
                throw new BusinessRuleException("This doctor profile already has a user account");
            }
            user.setDoctor(doctor);
        }
        AppUser saved = appUserRepository.save(user);
        String token = jwtService.generateToken(saved);
        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .username(saved.getUsername())
                .role(saved.getRole().name())
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
        AppUser user = ((HospitalUserDetails) auth.getPrincipal()).getUser();
        String token = jwtService.generateToken(user);
        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .username(user.getUsername())
                .role(user.getRole().name())
                .build();
    }

    @Transactional(readOnly = true)
    public CurrentUserResponse currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof HospitalUserDetails details)) {
            throw new BusinessRuleException("Not authenticated");
        }
        AppUser user = details.getUser();
        return CurrentUserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().name())
                .doctorId(user.getDoctor() != null ? user.getDoctor().getId() : null)
                .build();
    }
}
