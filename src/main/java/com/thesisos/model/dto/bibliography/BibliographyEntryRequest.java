package com.thesisos.model.dto.bibliography;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BibliographyEntryRequest {
    private String authors;
    private String year;
    @NotBlank
    private String title;
    private String journal;
    private String doi;
    private String url;
    private String volume;
    private String issue;
    private String pages;
    private String publisher;
    @NotBlank
    private String entryType;
    private String formattedApa;
    private String formattedIeee;
}
