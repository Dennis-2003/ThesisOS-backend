package com.thesisos.model.dto.document;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder
public class DocumentResponse {
    private UUID id;
    private UUID projectId;
    private String fileName;
    private long fileSize;
    private LocalDateTime uploadedAt;
}
