package com.thesisos.controller;

import com.thesisos.model.dto.question.ResearchQuestionRequest;
import com.thesisos.model.dto.question.ResearchQuestionResponse;
import com.thesisos.service.ResearchQuestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects/{projectId}/questions")
@RequiredArgsConstructor
public class ResearchQuestionController {

    private final ResearchQuestionService service;

    @GetMapping
    public ResponseEntity<List<ResearchQuestionResponse>> getAll(@PathVariable UUID projectId,
                                                                  @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(service.getByProject(projectId, userId));
    }

    @PostMapping
    public ResponseEntity<ResearchQuestionResponse> create(@PathVariable UUID projectId,
                                                            @Valid @RequestBody ResearchQuestionRequest req,
                                                            @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(projectId, req, userId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResearchQuestionResponse> update(@PathVariable UUID id,
                                                            @Valid @RequestBody ResearchQuestionRequest req,
                                                            @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(service.update(id, req, userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id, @AuthenticationPrincipal UUID userId) {
        service.softDelete(id, userId);
        return ResponseEntity.noContent().build();
    }
}
