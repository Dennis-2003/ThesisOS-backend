package com.thesisos.model.dto.search;

import lombok.Builder;
import lombok.Data;
import java.util.UUID;

@Data @Builder
public class SearchResult {
    private UUID id;
    private String type;
    private String title;
    private String snippet;
    private UUID projectId;
    private double relevance;
}
