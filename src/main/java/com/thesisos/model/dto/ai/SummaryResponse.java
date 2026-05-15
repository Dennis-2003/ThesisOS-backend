package com.thesisos.model.dto.ai;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data @Builder @AllArgsConstructor
public class SummaryResponse {
    private String summary;
    private String keyPoints;
}
