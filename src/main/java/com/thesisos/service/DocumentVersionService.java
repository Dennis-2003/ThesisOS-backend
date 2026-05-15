package com.thesisos.service;

import com.thesisos.model.dto.document.DocumentVersionResponse;
import com.thesisos.model.entity.DocumentVersion;
import com.thesisos.repository.DocumentVersionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentVersionService {

    private final DocumentVersionRepository repository;

    public List<DocumentVersionResponse> getByDocument(UUID documentId) {
        return repository.findByDocumentIdOrderByVersionNumberDesc(documentId).stream()
                .map(this::toResponse).toList();
    }

    private DocumentVersionResponse toResponse(DocumentVersion v) {
        return DocumentVersionResponse.builder().id(v.getId()).documentId(v.getDocument().getId())
                .versionNumber(v.getVersionNumber()).filePath(v.getFilePath())
                .fileSize(v.getFileSize()).changesSummary(v.getChangesSummary())
                .createdAt(v.getCreatedAt()).build();
    }
}
