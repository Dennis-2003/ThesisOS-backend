package com.thesisos.service;

import com.thesisos.exception.BadRequestException;
import com.thesisos.model.dto.auth.AuthResponse;
import com.thesisos.model.dto.auth.LoginRequest;
import com.thesisos.model.dto.auth.RefreshTokenRequest;
import com.thesisos.model.dto.auth.RegisterRequest;
import com.thesisos.model.entity.RefreshToken;
import com.thesisos.model.entity.User;
import com.thesisos.repository.UserRepository;
import com.thesisos.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final AuthenticationManager authenticationManager;
    private final RefreshTokenService refreshTokenService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Intento de registro con email existente: {}", request.getEmail());
            throw new BadRequestException("El email ya esta registrado");
        }

        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .build();

        user = userRepository.save(user);
        String accessToken = tokenProvider.generateToken(user.getId(), user.getEmail());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());

        log.info("Usuario registrado: {} ({})", user.getEmail(), user.getId());
        return buildAuthResponse(user, accessToken, refreshToken.getToken());
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("Usuario no encontrado"));

        String accessToken = tokenProvider.generateToken(user.getId(), user.getEmail());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());

        log.info("Usuario autenticado: {}", user.getEmail());
        return buildAuthResponse(user, accessToken, refreshToken.getToken());
    }

    public AuthResponse refresh(RefreshTokenRequest request) {
        RefreshToken storedToken = refreshTokenService.verifyRefreshToken(request.getRefreshToken());

        User user = userRepository.findById(storedToken.getUserId())
                .orElseThrow(() -> new BadRequestException("Usuario no encontrado"));

        String newAccessToken = tokenProvider.generateToken(user.getId(), user.getEmail());
        RefreshToken newRefreshToken = refreshTokenService.createRefreshToken(user.getId());

        log.debug("Token refrescado para usuario: {}", user.getId());
        return buildAuthResponse(user, newAccessToken, newRefreshToken.getToken());
    }

    private AuthResponse buildAuthResponse(User user, String accessToken, String refreshToken) {
        return AuthResponse.builder()
                .token(accessToken)
                .refreshToken(refreshToken)
                .type("Bearer")
                .userId(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .build();
    }
}
