package com.thesisos.service;

import com.thesisos.exception.ResourceNotFoundException;
import com.thesisos.model.dto.milestone.MilestoneRequest;
import com.thesisos.model.dto.milestone.MilestoneResponse;
import com.thesisos.model.entity.Milestone;
import com.thesisos.model.entity.Project;
import com.thesisos.repository.MilestoneRepository;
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
public class MilestoneService {

    private final MilestoneRepository repository;
    private final ProjectService projectService;

    public List<MilestoneResponse> getByProject(UUID projectId, UUID userId) {
        projectService.findProjectForUser(projectId, userId);
        return repository.findByProjectIdOrderByDueDateAsc(projectId).stream()
                .map(this::toResponse).toList();
    }

    @Transactional
    public MilestoneResponse create(UUID projectId, MilestoneRequest req, UUID userId) {
        Project project = projectService.findProjectForUser(projectId, userId);
        Milestone ms = Milestone.builder().project(project).title(req.getTitle())
                .description(req.getDescription()).dueDate(req.getDueDate())
                .status(req.getStatus() != null ? req.getStatus() : "pending").build();
        ms = repository.save(ms);
        log.info("Hito creado: {} en proyecto {}", ms.getTitle(), projectId);
        return toResponse(ms);
    }

    @Transactional
    public MilestoneResponse update(UUID id, MilestoneRequest req, UUID userId) {
        Milestone ms = findForUser(id, userId);
        ms.setTitle(req.getTitle()); ms.setDescription(req.getDescription());
        ms.setDueDate(req.getDueDate());
        if (req.getStatus() != null) {
            ms.setStatus(req.getStatus());
            if (req.getStatus().equals("completed") && ms.getCompletedAt() == null)
                ms.setCompletedAt(LocalDateTime.now());
        }
        ms = repository.save(ms);
        return toResponse(ms);
    }

    @Transactional
    public void softDelete(UUID id, UUID userId) {
        Milestone ms = findForUser(id, userId);
        ms.setDeletedAt(LocalDateTime.now());
        repository.save(ms);
    }

    private Milestone findForUser(UUID id, UUID userId) {
        Milestone ms = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hito", id));
        if (!ms.getProject().getUser().getId().equals(userId))
            throw new ResourceNotFoundException("Hito", id);
        return ms;
    }

    private MilestoneResponse toResponse(Milestone ms) {
        return MilestoneResponse.builder().id(ms.getId()).projectId(ms.getProject().getId())
                .title(ms.getTitle()).description(ms.getDescription()).dueDate(ms.getDueDate())
                .status(ms.getStatus()).completedAt(ms.getCompletedAt())
                .createdAt(ms.getCreatedAt()).build();
    }
}
