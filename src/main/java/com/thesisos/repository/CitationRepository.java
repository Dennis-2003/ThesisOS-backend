package com.thesisos.repository;

import com.thesisos.model.entity.Citation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface CitationRepository extends JpaRepository<Citation, UUID> {
    List<Citation> findByProjectIdOrderByFormattedApa(UUID projectId);
    Page<Citation> findByProjectId(UUID projectId, Pageable pageable);
}
