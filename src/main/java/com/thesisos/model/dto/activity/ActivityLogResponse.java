package com.thesisos.model.dto.activity;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder
public class ActivityLogResponse {
    private UUID id;
    private UUID projectId;
    private UUID userId;
    private String userFullName;
    private String action;
    private String entityType;
    private UUID entityId;
    private String details;
    private LocalDateTime createdAt;
}
