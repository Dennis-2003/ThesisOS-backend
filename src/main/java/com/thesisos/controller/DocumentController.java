package com.thesisos.controller;

import com.thesisos.model.dto.document.DocumentResponse;
import com.thesisos.model.dto.document.DocumentVersionResponse;
import com.thesisos.service.DocumentService;
import com.thesisos.service.DocumentVersionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;
    private final DocumentVersionService documentVersionService;

    @PostMapping("/api/projects/{projectId}/documents")
    public ResponseEntity<DocumentResponse> upload(@PathVariable UUID projectId,
                                                    @RequestParam("file") MultipartFile file,
                                                    @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(documentService.upload(projectId, file, userId));
    }

    @GetMapping("/api/projects/{projectId}/documents")
    public ResponseEntity<List<DocumentResponse>> getByProject(@PathVariable UUID projectId,
                                                                @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(documentService.getByProject(projectId, userId));
    }

    @GetMapping("/api/documents/{id}/versions")
    public ResponseEntity<List<DocumentVersionResponse>> getVersions(@PathVariable UUID id,
                                                                      @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(documentVersionService.getByDocument(id));
    }

    @DeleteMapping("/api/documents/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id,
                                       @AuthenticationPrincipal UUID userId) {
        documentService.softDelete(id, userId);
        return ResponseEntity.noContent().build();
    }
}
