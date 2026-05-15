package com.thesisos.service;

import com.thesisos.exception.ResourceNotFoundException;
import com.thesisos.model.dto.annotation.AnnotationRequest;
import com.thesisos.model.dto.annotation.AnnotationResponse;
import com.thesisos.model.entity.Annotation;
import com.thesisos.model.entity.Document;
import com.thesisos.model.entity.User;
import com.thesisos.repository.AnnotationRepository;
import com.thesisos.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnnotationService {

    private final AnnotationRepository repository;
    private final DocumentService documentService;
    private final UserRepository userRepository;

    public List<AnnotationResponse> getByDocument(UUID documentId, UUID userId) {
        Document doc = documentService.findById(documentId);
        if (!doc.getProject().getUser().getId().equals(userId))
            throw new ResourceNotFoundException("Documento", documentId);
        return repository.findByDocumentIdOrderByPageNumberAscStartOffsetAsc(documentId).stream()
                .map(this::toResponse).toList();
    }

    @Transactional
    public AnnotationResponse create(UUID documentId, AnnotationRequest req, UUID userId) {
        Document doc = documentService.findById(documentId);
        if (!doc.getProject().getUser().getId().equals(userId))
            throw new ResourceNotFoundException("Documento", documentId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", userId));
        Annotation annotation = Annotation.builder().document(doc).user(user)
                .pageNumber(req.getPageNumber()).startOffset(req.getStartOffset())
                .endOffset(req.getEndOffset()).selectedText(req.getSelectedText())
                .note(req.getNote()).color(req.getColor()).build();
        annotation = repository.save(annotation);
        return toResponse(annotation);
    }

    @Transactional
    public void softDelete(UUID id, UUID userId) {
        Annotation annotation = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Anotacion", id));
        if (!annotation.getDocument().getProject().getUser().getId().equals(userId))
            throw new ResourceNotFoundException("Anotacion", id);
        annotation.setDeletedAt(LocalDateTime.now());
        repository.save(annotation);
    }

    private AnnotationResponse toResponse(Annotation a) {
        return AnnotationResponse.builder().id(a.getId()).documentId(a.getDocument().getId())
                .userId(a.getUser().getId()).pageNumber(a.getPageNumber())
                .startOffset(a.getStartOffset()).endOffset(a.getEndOffset())
                .selectedText(a.getSelectedText()).note(a.getNote()).color(a.getColor())
                .createdAt(a.getCreatedAt()).build();
    }
}
