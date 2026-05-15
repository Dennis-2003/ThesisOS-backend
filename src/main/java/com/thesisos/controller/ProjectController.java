package com.thesisos.controller;

import com.thesisos.model.dto.common.PagedResponse;
import com.thesisos.model.dto.project.ProjectRequest;
import com.thesisos.model.dto.project.ProjectResponse;
import com.thesisos.service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @GetMapping
    public ResponseEntity<PagedResponse<ProjectResponse>> getAll(
            @AuthenticationPrincipal UUID userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(projectService.getAllByUser(userId, page, size));
    }

    @PostMapping
    public ResponseEntity<ProjectResponse> create(@Valid @RequestBody ProjectRequest request,
                                                   @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(projectService.create(request, userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> getById(@PathVariable UUID id,
                                                    @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(projectService.getById(id, userId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponse> update(@PathVariable UUID id,
                                                   @Valid @RequestBody ProjectRequest request,
                                                   @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(projectService.update(id, request, userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id,
                                       @AuthenticationPrincipal UUID userId) {
        projectService.softDelete(id, userId);
        return ResponseEntity.noContent().build();
    }
}
