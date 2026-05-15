package com.thesisos.model.dto.question;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResearchQuestionRequest {
    @NotBlank
    private String type;
    @NotBlank
    private String questionText;
    private String status;
    private Integer sortOrder;
}
