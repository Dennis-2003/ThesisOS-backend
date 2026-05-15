package com.thesisos.model.dto.milestone;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder
public class MilestoneResponse {
    private UUID id;
    private UUID projectId;
    private String title;
    private String description;
    private LocalDate dueDate;
    private String status;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
}
