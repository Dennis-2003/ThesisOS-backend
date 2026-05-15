package com.thesisos.controller;

import com.thesisos.model.dto.search.SearchRequest;
import com.thesisos.model.dto.search.SearchResult;
import com.thesisos.service.SearchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @PostMapping
    public ResponseEntity<List<SearchResult>> search(@Valid @RequestBody SearchRequest request,
                                                      @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(searchService.search(request.getQuery(), userId));
    }

    @GetMapping
    public ResponseEntity<List<SearchResult>> searchGet(@RequestParam String q,
                                                         @AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(searchService.search(q, userId));
    }
}
