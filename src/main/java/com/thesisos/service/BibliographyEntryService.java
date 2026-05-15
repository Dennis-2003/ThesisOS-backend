package com.thesisos.service;

import com.thesisos.exception.ResourceNotFoundException;
import com.thesisos.model.dto.bibliography.BibliographyEntryRequest;
import com.thesisos.model.dto.bibliography.BibliographyEntryResponse;
import com.thesisos.model.entity.BibliographyEntry;
import com.thesisos.model.entity.Project;
import com.thesisos.repository.BibliographyEntryRepository;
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
public class BibliographyEntryService {

    private final BibliographyEntryRepository repository;
    private final ProjectService projectService;

    public List<BibliographyEntryResponse> getByProject(UUID projectId, UUID userId) {
        projectService.findProjectForUser(projectId, userId);
        return repository.findByProjectIdOrderByCreatedAtDesc(projectId).stream()
                .map(this::toResponse).toList();
    }

    @Transactional
    public BibliographyEntryResponse create(UUID projectId, BibliographyEntryRequest req, UUID userId) {
        Project project = projectService.findProjectForUser(projectId, userId);
        BibliographyEntry entry = BibliographyEntry.builder().project(project)
                .authors(req.getAuthors()).year(req.getYear()).title(req.getTitle())
                .journal(req.getJournal()).doi(req.getDoi()).url(req.getUrl())
                .volume(req.getVolume()).issue(req.getIssue()).pages(req.getPages())
                .publisher(req.getPublisher()).entryType(req.getEntryType())
                .formattedApa(req.getFormattedApa()).formattedIeee(req.getFormattedIeee()).build();
        entry = repository.save(entry);
        log.info("Entrada bibliografica creada en proyecto {}", projectId);
        return toResponse(entry);
    }

    @Transactional
    public BibliographyEntryResponse update(UUID id, BibliographyEntryRequest req, UUID userId) {
        BibliographyEntry entry = findForUser(id, userId);
        entry.setAuthors(req.getAuthors()); entry.setYear(req.getYear());
        entry.setTitle(req.getTitle()); entry.setJournal(req.getJournal());
        entry.setDoi(req.getDoi()); entry.setUrl(req.getUrl());
        entry.setVolume(req.getVolume()); entry.setIssue(req.getIssue());
        entry.setPages(req.getPages()); entry.setPublisher(req.getPublisher());
        entry.setEntryType(req.getEntryType());
        entry.setFormattedApa(req.getFormattedApa()); entry.setFormattedIeee(req.getFormattedIeee());
        entry = repository.save(entry);
        return toResponse(entry);
    }

    @Transactional
    public void softDelete(UUID id, UUID userId) {
        BibliographyEntry entry = findForUser(id, userId);
        entry.setDeletedAt(LocalDateTime.now());
        repository.save(entry);
    }

    private BibliographyEntry findForUser(UUID id, UUID userId) {
        BibliographyEntry entry = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Entrada bibliografica", id));
        if (!entry.getProject().getUser().getId().equals(userId))
            throw new ResourceNotFoundException("Entrada bibliografica", id);
        return entry;
    }

    private BibliographyEntryResponse toResponse(BibliographyEntry e) {
        return BibliographyEntryResponse.builder().id(e.getId()).projectId(e.getProject().getId())
                .authors(e.getAuthors()).year(e.getYear()).title(e.getTitle())
                .journal(e.getJournal()).doi(e.getDoi()).url(e.getUrl())
                .volume(e.getVolume()).issue(e.getIssue()).pages(e.getPages())
                .publisher(e.getPublisher()).entryType(e.getEntryType())
                .formattedApa(e.getFormattedApa()).formattedIeee(e.getFormattedIeee())
                .createdAt(e.getCreatedAt()).build();
    }
}
