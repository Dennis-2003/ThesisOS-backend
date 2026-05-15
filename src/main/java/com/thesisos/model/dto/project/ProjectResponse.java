package com.thesisos.model.dto.project;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder
public class ProjectResponse {
    private UUID id;
    private String title;
    private String description;
    private String citationStyle;
    private LocalDateTime createdAt;
    private int documentCount;
    private int citationCount;
}
