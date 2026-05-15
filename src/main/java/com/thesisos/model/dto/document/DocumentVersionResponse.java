package com.thesisos.model.dto.document;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder
public class DocumentVersionResponse {
    private UUID id;
    private UUID documentId;
    private Integer versionNumber;
    private String filePath;
    private Long fileSize;
    private String changesSummary;
    private LocalDateTime createdAt;
}
