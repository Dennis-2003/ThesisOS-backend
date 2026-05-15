package com.thesisos.model.dto.citation;

import lombok.Builder;
import lombok.Data;
import java.util.UUID;

@Data @Builder
public class CitationResponse {
    private UUID id;
    private UUID documentId;
    private String rawData;
    private String formattedApa;
    private String formattedIeee;
}
