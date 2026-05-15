package com.thesisos.service;

import com.thesisos.exception.BadRequestException;
import com.thesisos.exception.ResourceNotFoundException;
import com.thesisos.model.dto.collaborator.CollaboratorRequest;
import com.thesisos.model.dto.collaborator.CollaboratorResponse;
import com.thesisos.model.entity.Collaborator;
import com.thesisos.model.entity.Project;
import com.thesisos.model.entity.User;
import com.thesisos.repository.CollaboratorRepository;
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
public class CollaboratorService {

    private final CollaboratorRepository repository;
    private final ProjectService projectService;
    private final UserRepository userRepository;

    public List<CollaboratorResponse> getByProject(UUID projectId, UUID userId) {
        projectService.findProjectForUser(projectId, userId);
        return repository.findByProjectId(projectId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public CollaboratorResponse add(UUID projectId, CollaboratorRequest req, UUID userId) {
        projectService.findProjectForUser(projectId, userId);
        User targetUser;
        if (req.getUserId() != null) {
            targetUser = userRepository.findById(req.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("Usuario", req.getUserId()));
        } else {
            targetUser = userRepository.findByEmail(req.getEmail())
                    .orElseThrow(() -> new BadRequestException("Usuario no encontrado con email: " + req.getEmail()));
        }
        if (repository.existsByProjectIdAndUserId(projectId, targetUser.getId()))
            throw new BadRequestException("El usuario ya es colaborador de este proyecto");
        Collaborator collab = Collaborator.builder()
                .project(Project.builder().id(projectId).build())
                .user(targetUser).role(req.getRole()).permissions(req.getPermissions()).build();
        collab = repository.save(collab);
        log.info("Colaborador agregado {} al proyecto {}", targetUser.getEmail(), projectId);
        return toResponse(collab);
    }

    @Transactional
    public void remove(UUID projectId, UUID collabId, UUID userId) {
        projectService.findProjectForUser(projectId, userId);
        Collaborator collab = repository.findById(collabId)
                .orElseThrow(() -> new ResourceNotFoundException("Colaborador", collabId));
        collab.setDeletedAt(LocalDateTime.now());
        repository.save(collab);
    }

    private CollaboratorResponse toResponse(Collaborator c) {
        return CollaboratorResponse.builder().id(c.getId()).projectId(c.getProject().getId())
                .userId(c.getUser().getId()).userEmail(c.getUser().getEmail())
                .userFullName(c.getUser().getFullName()).role(c.getRole())
                .permissions(c.getPermissions()).createdAt(c.getCreatedAt()).build();
    }
}
