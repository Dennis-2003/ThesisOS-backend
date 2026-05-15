package com.thesisos.controller;

import com.thesisos.model.dto.collaborator.CollaboratorRequest;
import com.thesisos.model.dto.collaborator.CollaboratorResponse;
import com.thesisos.service.CollaboratorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects/{projectId}/collaborators")
@RequiredArgsConstructor
public class CollaboratorController {

    private final CollaboratorService service;

    @GetMapping
    public ResponseEntity<List<CollaboratorResponse>> getAll(@PathVariable UUID projectId,
                                                              @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(service.getByProject(projectId, userId));
    }

    @PostMapping
    public ResponseEntity<CollaboratorResponse> add(@PathVariable UUID projectId,
                                                     @Valid @RequestBody CollaboratorRequest req,
                                                     @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.add(projectId, req, userId));
    }

    @DeleteMapping("/{collabId}")
    public ResponseEntity<Void> remove(@PathVariable UUID projectId, @PathVariable UUID collabId,
                                       @AuthenticationPrincipal UUID userId) {
        service.remove(projectId, collabId, userId);
        return ResponseEntity.noContent().build();
    }
}
