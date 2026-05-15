package com.thesisos.service;

import com.thesisos.exception.ResourceNotFoundException;
import com.thesisos.mapper.ProjectMapper;
import com.thesisos.model.dto.common.PagedResponse;
import com.thesisos.model.dto.project.ProjectRequest;
import com.thesisos.model.dto.project.ProjectResponse;
import com.thesisos.model.entity.Project;
import com.thesisos.model.entity.User;
import com.thesisos.repository.ProjectRepository;
import com.thesisos.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ProjectMapper projectMapper;

    @Cacheable(value = "projects", key = "#userId + '-' + #page + '-' + #size")
    public PagedResponse<ProjectResponse> getAllByUser(UUID userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Project> projectPage = projectRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);

        List<ProjectResponse> content = projectPage.getContent()
                .stream()
                .map(projectMapper::toResponse)
                .toList();

        log.debug("Proyectos listados para usuario {}: {} resultados", userId, projectPage.getTotalElements());
        return new PagedResponse<>(
                content, projectPage.getNumber(), projectPage.getSize(),
                projectPage.getTotalElements(), projectPage.getTotalPages(),
                projectPage.isLast(), projectPage.isFirst());
    }

    @Cacheable(value = "projects", key = "#projectId")
    public ProjectResponse getById(UUID projectId, UUID userId) {
        Project project = findProjectForUser(projectId, userId);
        return projectMapper.toResponse(project);
    }

    @Transactional
    @CacheEvict(value = "projects", allEntries = true)
    public ProjectResponse create(ProjectRequest request, UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", userId));

        Project project = Project.builder()
                .user(user)
                .title(request.getTitle())
                .description(request.getDescription())
                .citationStyle(request.getCitationStyle())
                .build();

        project = projectRepository.save(project);
        log.info("Proyecto creado: {} para usuario {}", project.getTitle(), userId);
        return projectMapper.toResponse(project);
    }

    @Transactional
    @CacheEvict(value = "projects", allEntries = true)
    public ProjectResponse update(UUID projectId, ProjectRequest request, UUID userId) {
        Project project = findProjectForUser(projectId, userId);
        project.setTitle(request.getTitle());
        project.setDescription(request.getDescription());
        project.setCitationStyle(request.getCitationStyle());
        project = projectRepository.save(project);
        log.info("Proyecto actualizado: {}", projectId);
        return projectMapper.toResponse(project);
    }

    @Transactional
    @CacheEvict(value = "projects", allEntries = true)
    public void softDelete(UUID projectId, UUID userId) {
        Project project = findProjectForUser(projectId, userId);
        project.setDeletedAt(LocalDateTime.now());
        projectRepository.save(project);
        log.info("Proyecto eliminado (soft): {}", projectId);
    }

    public Project findProjectForUser(UUID projectId, UUID userId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Proyecto", projectId));
        if (!project.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Proyecto", projectId);
        }
        return project;
    }
}
