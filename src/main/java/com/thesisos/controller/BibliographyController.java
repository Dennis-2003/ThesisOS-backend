package com.thesisos.controller;

import com.thesisos.model.dto.bibliography.BibliographyEntryRequest;
import com.thesisos.model.dto.bibliography.BibliographyEntryResponse;
import com.thesisos.service.BibliographyEntryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects/{projectId}/bibliography")
@RequiredArgsConstructor
public class BibliographyController {

    private final BibliographyEntryService service;

    @GetMapping
    public ResponseEntity<List<BibliographyEntryResponse>> getAll(@PathVariable UUID projectId,
                                                                   @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(service.getByProject(projectId, userId));
    }

    @PostMapping
    public ResponseEntity<BibliographyEntryResponse> create(@PathVariable UUID projectId,
                                                             @Valid @RequestBody BibliographyEntryRequest req,
                                                             @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(projectId, req, userId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BibliographyEntryResponse> update(@PathVariable UUID id,
                                                             @Valid @RequestBody BibliographyEntryRequest req,
                                                             @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(service.update(id, req, userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id, @AuthenticationPrincipal UUID userId) {
        service.softDelete(id, userId);
        return ResponseEntity.noContent().build();
    }
}
