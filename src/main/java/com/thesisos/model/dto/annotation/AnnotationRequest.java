package com.thesisos.model.dto.annotation;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AnnotationRequest {
    private Integer pageNumber;
    private Integer startOffset;
    private Integer endOffset;
    private String selectedText;
    @NotBlank
    private String note;
    private String color;
}
