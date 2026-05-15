package com.thesisos.model.dto.question;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder
public class ResearchQuestionResponse {
    private UUID id;
    private UUID projectId;
    private String type;
    private String questionText;
    private String status;
    private Integer sortOrder;
    private LocalDateTime createdAt;
}
