package com.thesisos.controller;

import com.thesisos.model.dto.tag.TagRequest;
import com.thesisos.model.dto.tag.TagResponse;
import com.thesisos.service.TagService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects/{projectId}/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagService service;

    @GetMapping
    public ResponseEntity<List<TagResponse>> getAll(@PathVariable UUID projectId,
                                                     @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(service.getByProject(projectId, userId));
    }

    @PostMapping
    public ResponseEntity<TagResponse> create(@PathVariable UUID projectId,
                                               @Valid @RequestBody TagRequest req,
                                               @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(projectId, req, userId));
    }

    @PostMapping("/{tagId}/assign")
    public ResponseEntity<Void> assign(@PathVariable UUID projectId, @PathVariable UUID tagId,
                                       @AuthenticationPrincipal UUID userId) {
        service.assignTagToProject(projectId, tagId, userId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{tagId}/unassign")
    public ResponseEntity<Void> unassign(@PathVariable UUID projectId, @PathVariable UUID tagId,
                                         @AuthenticationPrincipal UUID userId) {
        service.unassignTagFromProject(projectId, tagId, userId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id, @AuthenticationPrincipal UUID userId) {
        service.delete(id, userId);
        return ResponseEntity.noContent().build();
    }
}
