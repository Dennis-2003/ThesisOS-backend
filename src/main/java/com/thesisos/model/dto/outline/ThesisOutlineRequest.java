package com.thesisos.model.dto.outline;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.UUID;

@Data
public class ThesisOutlineRequest {
    private UUID parentId;
    @NotBlank
    private String title;
    private String content;
    private Integer sortOrder;
}
