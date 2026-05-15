package com.thesisos.model.dto.annotation;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder
public class AnnotationResponse {
    private UUID id;
    private UUID documentId;
    private UUID userId;
    private Integer pageNumber;
    private Integer startOffset;
    private Integer endOffset;
    private String selectedText;
    private String note;
    private String color;
    private LocalDateTime createdAt;
}
