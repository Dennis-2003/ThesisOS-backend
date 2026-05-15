package com.thesisos.model.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data @AllArgsConstructor @Builder
public class AuthResponse {
    private String token;
    private String refreshToken;
    private String type;
    private UUID userId;
    private String email;
    private String fullName;
}
