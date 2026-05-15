package com.thesisos.model.dto.outline;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder
public class ThesisOutlineResponse {
    private UUID id;
    private UUID projectId;
    private UUID parentId;
    private String title;
    private String content;
    private Integer sortOrder;
    private LocalDateTime createdAt;
}
