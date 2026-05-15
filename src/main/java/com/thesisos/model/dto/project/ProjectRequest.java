package com.thesisos.model.dto.project;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ProjectRequest {
    @NotBlank
    private String title;

    private String description;

    @NotBlank
    private String citationStyle;
}
