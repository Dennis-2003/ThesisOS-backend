package com.thesisos.service;

import com.thesisos.exception.ResourceNotFoundException;
import com.thesisos.model.dto.outline.ThesisOutlineRequest;
import com.thesisos.model.dto.outline.ThesisOutlineResponse;
import com.thesisos.model.entity.Project;
import com.thesisos.model.entity.ThesisOutline;
import com.thesisos.repository.ThesisOutlineRepository;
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
public class ThesisOutlineService {

    private final ThesisOutlineRepository repository;
    private final ProjectService projectService;

    public List<ThesisOutlineResponse> getByProject(UUID projectId, UUID userId) {
        projectService.findProjectForUser(projectId, userId);
        return repository.findByProjectIdOrderBySortOrder(projectId).stream()
                .map(this::toResponse).toList();
    }

    @Transactional
    public ThesisOutlineResponse create(UUID projectId, ThesisOutlineRequest req, UUID userId) {
        Project project = projectService.findProjectForUser(projectId, userId);
        ThesisOutline outline = ThesisOutline.builder()
                .project(project).parentId(req.getParentId()).title(req.getTitle())
                .content(req.getContent()).sortOrder(req.getSortOrder()).build();
        outline = repository.save(outline);
        log.info("Seccion de esquema creada: {} en proyecto {}", outline.getTitle(), projectId);
        return toResponse(outline);
    }

    @Transactional
    public ThesisOutlineResponse update(UUID id, ThesisOutlineRequest req, UUID userId) {
        ThesisOutline outline = findForUser(id, userId);
        outline.setTitle(req.getTitle());
        outline.setContent(req.getContent());
        outline.setParentId(req.getParentId());
        outline.setSortOrder(req.getSortOrder());
        outline = repository.save(outline);
        return toResponse(outline);
    }

    @Transactional
    public void softDelete(UUID id, UUID userId) {
        ThesisOutline outline = findForUser(id, userId);
        outline.setDeletedAt(LocalDateTime.now());
        repository.save(outline);
    }

    private ThesisOutline findForUser(UUID id, UUID userId) {
        ThesisOutline outline = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Esquema", id));
        if (!outline.getProject().getUser().getId().equals(userId))
            throw new ResourceNotFoundException("Esquema", id);
        return outline;
    }

    private ThesisOutlineResponse toResponse(ThesisOutline o) {
        return ThesisOutlineResponse.builder().id(o.getId()).projectId(o.getProject().getId())
                .parentId(o.getParentId()).title(o.getTitle()).content(o.getContent())
                .sortOrder(o.getSortOrder()).createdAt(o.getCreatedAt()).build();
    }
}
