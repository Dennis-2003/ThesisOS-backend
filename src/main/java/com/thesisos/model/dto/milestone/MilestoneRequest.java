package com.thesisos.model.dto.milestone;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalDate;

@Data
public class MilestoneRequest {
    @NotBlank
    private String title;
    private String description;
    private LocalDate dueDate;
    private String status;
}
