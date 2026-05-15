package com.thesisos.repository;

import com.thesisos.model.entity.ThesisOutline;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ThesisOutlineRepository extends JpaRepository<ThesisOutline, UUID> {
    List<ThesisOutline> findByProjectIdOrderBySortOrder(UUID projectId);
}
