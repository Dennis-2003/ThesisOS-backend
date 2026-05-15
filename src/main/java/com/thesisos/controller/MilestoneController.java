package com.thesisos.controller;

import com.thesisos.model.dto.milestone.MilestoneRequest;
import com.thesisos.model.dto.milestone.MilestoneResponse;
import com.thesisos.service.MilestoneService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects/{projectId}/milestones")
@RequiredArgsConstructor
public class MilestoneController {

    private final MilestoneService service;

    @GetMapping
    public ResponseEntity<List<MilestoneResponse>> getAll(@PathVariable UUID projectId,
                                                          @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(service.getByProject(projectId, userId));
    }

    @PostMapping
    public ResponseEntity<MilestoneResponse> create(@PathVariable UUID projectId,
                                                     @Valid @RequestBody MilestoneRequest req,
                                                     @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(projectId, req, userId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MilestoneResponse> update(@PathVariable UUID id,
                                                     @Valid @RequestBody MilestoneRequest req,
                                                     @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(service.update(id, req, userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id, @AuthenticationPrincipal UUID userId) {
        service.softDelete(id, userId);
        return ResponseEntity.noContent().build();
    }
}
