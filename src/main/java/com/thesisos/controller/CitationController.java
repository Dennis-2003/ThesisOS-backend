package com.thesisos.controller;

import com.thesisos.model.dto.citation.CitationRequest;
import com.thesisos.model.dto.citation.CitationResponse;
import com.thesisos.service.CitationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects/{projectId}/citations")
@RequiredArgsConstructor
public class CitationController {

    private final CitationService citationService;

    @GetMapping
    public ResponseEntity<List<CitationResponse>> getAll(@PathVariable UUID projectId,
                                                          @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(citationService.getByProject(projectId, userId));
    }

    @PostMapping
    public ResponseEntity<CitationResponse> create(@PathVariable UUID projectId,
                                                    @Valid @RequestBody CitationRequest request,
                                                    @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(citationService.create(projectId, request, userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID projectId,
                                       @PathVariable UUID id,
                                       @AuthenticationPrincipal UUID userId) {
        citationService.softDelete(id, userId);
        return ResponseEntity.noContent().build();
    }
}
