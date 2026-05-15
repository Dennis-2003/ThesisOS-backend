package com.thesisos.model.dto.bibliography;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder
public class BibliographyEntryResponse {
    private UUID id;
    private UUID projectId;
    private String authors;
    private String year;
    private String title;
    private String journal;
    private String doi;
    private String url;
    private String volume;
    private String issue;
    private String pages;
    private String publisher;
    private String entryType;
    private String formattedApa;
    private String formattedIeee;
    private LocalDateTime createdAt;
}
