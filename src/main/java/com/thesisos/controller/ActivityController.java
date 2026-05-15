package com.thesisos.controller;

import com.thesisos.model.dto.activity.ActivityLogResponse;
import com.thesisos.service.ActivityLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects/{projectId}/activity")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityLogService service;

    @GetMapping
    public ResponseEntity<Page<ActivityLogResponse>> getAll(@PathVariable UUID projectId,
                                                             @AuthenticationPrincipal UUID userId,
                                                             @RequestParam(defaultValue = "0") int page,
                                                             @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(service.getByProject(projectId, userId, page, size));
    }
}
