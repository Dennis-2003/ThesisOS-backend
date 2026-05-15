package com.thesisos.controller;

import com.thesisos.model.dto.outline.ThesisOutlineRequest;
import com.thesisos.model.dto.outline.ThesisOutlineResponse;
import com.thesisos.service.ThesisOutlineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects/{projectId}/outline")
@RequiredArgsConstructor
public class ThesisOutlineController {

    private final ThesisOutlineService service;

    @GetMapping
    public ResponseEntity<List<ThesisOutlineResponse>> getAll(@PathVariable UUID projectId,
                                                               @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(service.getByProject(projectId, userId));
    }

    @PostMapping
    public ResponseEntity<ThesisOutlineResponse> create(@PathVariable UUID projectId,
                                                         @Valid @RequestBody ThesisOutlineRequest req,
                                                         @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(projectId, req, userId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ThesisOutlineResponse> update(@PathVariable UUID id,
                                                         @Valid @RequestBody ThesisOutlineRequest req,
                                                         @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(service.update(id, req, userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id, @AuthenticationPrincipal UUID userId) {
        service.softDelete(id, userId);
        return ResponseEntity.noContent().build();
    }
}
