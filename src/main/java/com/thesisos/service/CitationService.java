package com.thesisos.service;

import com.thesisos.exception.ResourceNotFoundException;
import com.thesisos.mapper.CitationMapper;
import com.thesisos.model.dto.citation.CitationRequest;
import com.thesisos.model.dto.citation.CitationResponse;
import com.thesisos.model.entity.Citation;
import com.thesisos.model.entity.Document;
import com.thesisos.model.entity.Project;
import com.thesisos.repository.CitationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CitationService {

    private final CitationRepository citationRepository;
    private final ProjectService projectService;
    private final DocumentService documentService;
    private final CitationMapper citationMapper;

    @Cacheable(value = "citations", key = "#projectId")
    public List<CitationResponse> getByProject(UUID projectId, UUID userId) {
        projectService.findProjectForUser(projectId, userId);
        return citationRepository.findByProjectIdOrderByFormattedApa(projectId)
                .stream()
                .map(citationMapper::toResponse)
                .toList();
    }

    @Transactional
    @CacheEvict(value = "citations", allEntries = true)
    public CitationResponse create(UUID projectId, CitationRequest request, UUID userId) {
        Project project = projectService.findProjectForUser(projectId, userId);
        Document document = null;
        if (request.getDocumentId() != null) {
            document = documentService.findById(request.getDocumentId());
        }

        Citation citation = Citation.builder()
                .project(project)
                .document(document)
                .rawData(request.getRawData())
                .formattedApa(request.getFormattedApa())
                .formattedIeee(request.getFormattedIeee())
                .build();

        citation = citationRepository.save(citation);
        log.info("Cita creada en proyecto {}", projectId);
        return citationMapper.toResponse(citation);
    }

    @Transactional
    @CacheEvict(value = "citations", allEntries = true)
    public void softDelete(UUID citationId, UUID userId) {
        Citation citation = citationRepository.findById(citationId)
                .orElseThrow(() -> new ResourceNotFoundException("Cita", citationId));
        if (!citation.getProject().getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Cita", citationId);
        }
        citation.setDeletedAt(LocalDateTime.now());
        citationRepository.save(citation);
        log.info("Cita eliminada (soft): {}", citationId);
    }
}
