package com.thesisos.service;

import com.thesisos.exception.TokenRefreshException;
import com.thesisos.model.entity.RefreshToken;
import com.thesisos.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${app.jwt.refresh-token-expiration}")
    private long refreshTokenDurationMs;

    @Transactional
    public RefreshToken createRefreshToken(UUID userId) {
        refreshTokenRepository.deleteByUserId(userId);

        RefreshToken refreshToken = RefreshToken.builder()
                .userId(userId)
                .token(UUID.randomUUID().toString())
                .expiresAt(LocalDateTime.now().plusSeconds(refreshTokenDurationMs / 1000))
                .build();

        refreshToken = refreshTokenRepository.save(refreshToken);
        log.debug("Refresh token creado para usuario: {}", userId);
        return refreshToken;
    }

    public RefreshToken verifyRefreshToken(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new TokenRefreshException("Refresh token invalido"));

        if (refreshToken.isExpired()) {
            refreshTokenRepository.delete(refreshToken);
            log.warn("Refresh token expirado: {}", token);
            throw new TokenRefreshException("Refresh token expirado. Inicia sesion nuevamente.");
        }

        if (refreshToken.isRevoked()) {
            log.warn("Refresh token revocado: {}", token);
            throw new TokenRefreshException("Refresh token revocado");
        }

        return refreshToken;
    }

    @Transactional
    public void revokeAllUserTokens(UUID userId) {
        refreshTokenRepository.deleteByUserId(userId);
        log.info("Tokens revocados para usuario: {}", userId);
    }
}
