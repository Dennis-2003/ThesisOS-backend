package com.thesisos.model.dto.tag;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder
public class TagResponse {
    private UUID id;
    private UUID projectId;
    private String name;
    private String color;
    private LocalDateTime createdAt;
}
