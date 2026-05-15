package com.thesisos.model.dto.collaborator;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.UUID;

@Data
public class CollaboratorRequest {
    private UUID userId;
    @Email
    private String email;
    @NotBlank
    private String role;
    @NotBlank
    private String permissions;
}
