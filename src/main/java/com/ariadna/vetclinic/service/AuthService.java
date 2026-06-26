package com.ariadna.vetclinic.service;

import com.ariadna.vetclinic.dto.request.LoginRequest;
import com.ariadna.vetclinic.dto.request.RegisterRequest;
import com.ariadna.vetclinic.dto.response.AuthResponse;
import com.ariadna.vetclinic.exception.ConflictException;
import com.ariadna.vetclinic.model.User;
import com.ariadna.vetclinic.repository.UserRepository;
import com.ariadna.vetclinic.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Ya existe un usuario con el email: " + request.getEmail());
        }

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .rol(request.getRol())
                .build();

        userRepository.save(user);

        String token = jwtUtil.generateToken(user.getEmail(), user.getRol().name());

        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .rol(user.getRol())
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        String token = jwtUtil.generateToken(user.getEmail(), user.getRol().name());

        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .rol(user.getRol())
                .build();
    }
}