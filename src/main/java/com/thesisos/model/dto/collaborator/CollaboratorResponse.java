package com.thesisos.model.dto.collaborator;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder
public class CollaboratorResponse {
    private UUID id;
    private UUID projectId;
    private UUID userId;
    private String userEmail;
    private String userFullName;
    private String role;
    private String permissions;
    private LocalDateTime createdAt;
}
