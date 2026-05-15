package com.thesisos.model.dto.citation;

import lombok.Data;
import java.util.UUID;

@Data
public class CitationRequest {
    private UUID documentId;
    private String rawData;
    private String formattedApa;
    private String formattedIeee;
}
