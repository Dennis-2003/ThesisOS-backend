package com.thesisos.service;

import com.thesisos.exception.ResourceNotFoundException;
import com.thesisos.model.dto.question.ResearchQuestionRequest;
import com.thesisos.model.dto.question.ResearchQuestionResponse;
import com.thesisos.model.entity.Project;
import com.thesisos.model.entity.ResearchQuestion;
import com.thesisos.repository.ResearchQuestionRepository;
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
public class ResearchQuestionService {

    private final ResearchQuestionRepository repository;
    private final ProjectService projectService;

    public List<ResearchQuestionResponse> getByProject(UUID projectId, UUID userId) {
        projectService.findProjectForUser(projectId, userId);
        return repository.findByProjectIdOrderBySortOrder(projectId).stream()
                .map(this::toResponse).toList();
    }

    @Transactional
    public ResearchQuestionResponse create(UUID projectId, ResearchQuestionRequest req, UUID userId) {
        Project project = projectService.findProjectForUser(projectId, userId);
        ResearchQuestion q = ResearchQuestion.builder().project(project)
                .type(req.getType()).questionText(req.getQuestionText())
                .status(req.getStatus() != null ? req.getStatus() : "pending")
                .sortOrder(req.getSortOrder()).build();
        q = repository.save(q);
        log.info("Pregunta de investigacion creada en proyecto {}", projectId);
        return toResponse(q);
    }

    @Transactional
    public ResearchQuestionResponse update(UUID id, ResearchQuestionRequest req, UUID userId) {
        ResearchQuestion q = findForUser(id, userId);
        q.setType(req.getType());
        q.setQuestionText(req.getQuestionText());
        if (req.getStatus() != null) q.setStatus(req.getStatus());
        q.setSortOrder(req.getSortOrder());
        q = repository.save(q);
        return toResponse(q);
    }

    @Transactional
    public void softDelete(UUID id, UUID userId) {
        ResearchQuestion q = findForUser(id, userId);
        q.setDeletedAt(LocalDateTime.now());
        repository.save(q);
    }

    private ResearchQuestion findForUser(UUID id, UUID userId) {
        ResearchQuestion q = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pregunta", id));
        if (!q.getProject().getUser().getId().equals(userId))
            throw new ResourceNotFoundException("Pregunta", id);
        return q;
    }

    private ResearchQuestionResponse toResponse(ResearchQuestion q) {
        return ResearchQuestionResponse.builder().id(q.getId()).projectId(q.getProject().getId())
                .type(q.getType()).questionText(q.getQuestionText()).status(q.getStatus())
                .sortOrder(q.getSortOrder()).createdAt(q.getCreatedAt()).build();
    }
}
