package com.thesisos.controller;

import com.thesisos.model.dto.annotation.AnnotationRequest;
import com.thesisos.model.dto.annotation.AnnotationResponse;
import com.thesisos.service.AnnotationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class AnnotationController {

    private final AnnotationService service;

    @GetMapping("/api/documents/{documentId}/annotations")
    public ResponseEntity<List<AnnotationResponse>> getByDocument(@PathVariable UUID documentId,
                                                                   @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(service.getByDocument(documentId, userId));
    }

    @PostMapping("/api/documents/{documentId}/annotations")
    public ResponseEntity<AnnotationResponse> create(@PathVariable UUID documentId,
                                                      @Valid @RequestBody AnnotationRequest req,
                                                      @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(documentId, req, userId));
    }

    @DeleteMapping("/api/annotations/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id, @AuthenticationPrincipal UUID userId) {
        service.softDelete(id, userId);
        return ResponseEntity.noContent().build();
    }
}
