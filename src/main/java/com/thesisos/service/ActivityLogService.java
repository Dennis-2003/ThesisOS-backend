package com.thesisos.service;

import com.thesisos.model.dto.activity.ActivityLogResponse;
import com.thesisos.model.entity.ActivityLog;
import com.thesisos.model.entity.Project;
import com.thesisos.model.entity.User;
import com.thesisos.repository.ActivityLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ActivityLogService {

    private final ActivityLogRepository repository;

    public Page<ActivityLogResponse> getByProject(UUID projectId, UUID userId, int page, int size) {
        Page<ActivityLog> logs = repository.findByProjectIdOrderByCreatedAtDesc(projectId, PageRequest.of(page, size));
        return logs.map(this::toResponse);
    }

    @Transactional
    public void log(UUID projectId, UUID userId, String action, String entityType, UUID entityId, String details) {
        ActivityLog al = ActivityLog.builder()
                .project(Project.builder().id(projectId).build())
                .user(User.builder().id(userId).build())
                .action(action).entityType(entityType).entityId(entityId).details(details).build();
        repository.save(al);
    }

    private ActivityLogResponse toResponse(ActivityLog al) {
        return ActivityLogResponse.builder().id(al.getId()).projectId(al.getProject().getId())
                .userId(al.getUser().getId()).userFullName(al.getUser().getFullName())
                .action(al.getAction()).entityType(al.getEntityType())
                .entityId(al.getEntityId()).details(al.getDetails())
                .createdAt(al.getCreatedAt()).build();
    }
}
