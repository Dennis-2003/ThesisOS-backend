package com.thesisos.controller;

import com.thesisos.model.dto.ai.ChatRequest;
import com.thesisos.model.dto.ai.ChatResponse;
import com.thesisos.model.dto.ai.SummaryResponse;
import com.thesisos.service.AiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    @PostMapping("/api/projects/{projectId}/ai/chat")
    public ResponseEntity<ChatResponse> chat(@PathVariable UUID projectId,
                                              @Valid @RequestBody ChatRequest request,
                                              @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(aiService.chat(projectId, request.getMessage(), userId));
    }

    @PostMapping("/api/documents/{documentId}/ai/summary")
    public ResponseEntity<SummaryResponse> summarize(@PathVariable UUID documentId,
                                                      @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(aiService.summarize(documentId, userId));
    }

    @PostMapping("/api/projects/{projectId}/ai/suggest-citations")
    public ResponseEntity<List<String>> suggestCitations(@PathVariable UUID projectId,
                                                          @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(aiService.suggestCitations(projectId, userId));
    }
}
