package com.thesisos.service;

import com.thesisos.exception.BadRequestException;
import com.thesisos.exception.ResourceNotFoundException;
import com.thesisos.model.dto.tag.TagRequest;
import com.thesisos.model.dto.tag.TagResponse;
import com.thesisos.model.entity.Project;
import com.thesisos.model.entity.Tag;
import com.thesisos.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TagService {

    private final TagRepository repository;
    private final ProjectService projectService;

    public List<TagResponse> getByProject(UUID projectId, UUID userId) {
        projectService.findProjectForUser(projectId, userId);
        return repository.findByProjectIdOrProjectIsNullOrderByName(projectId).stream()
                .map(this::toResponse).toList();
    }

    @Transactional
    public TagResponse create(UUID projectId, TagRequest req, UUID userId) {
        Project project = projectService.findProjectForUser(projectId, userId);
        Tag tag = Tag.builder().project(project).name(req.getName()).color(req.getColor()).build();
        tag = repository.save(tag);
        project.getTags().add(tag);
        return toResponse(tag);
    }

    @Transactional
    public void assignTagToProject(UUID projectId, UUID tagId, UUID userId) {
        Project project = projectService.findProjectForUser(projectId, userId);
        Tag tag = repository.findById(tagId)
                .orElseThrow(() -> new ResourceNotFoundException("Tag", tagId));
        project.getTags().add(tag);
        log.info("Tag {} asignado al proyecto {}", tag.getName(), projectId);
    }

    @Transactional
    public void unassignTagFromProject(UUID projectId, UUID tagId, UUID userId) {
        Project project = projectService.findProjectForUser(projectId, userId);
        project.getTags().removeIf(t -> t.getId().equals(tagId));
    }

    @Transactional
    public void delete(UUID id, UUID userId) {
        Tag tag = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag", id));
        repository.delete(tag);
    }

    private TagResponse toResponse(Tag t) {
        return TagResponse.builder().id(t.getId())
                .projectId(t.getProject() != null ? t.getProject().getId() : null)
                .name(t.getName()).color(t.getColor()).createdAt(t.getCreatedAt()).build();
    }
}
