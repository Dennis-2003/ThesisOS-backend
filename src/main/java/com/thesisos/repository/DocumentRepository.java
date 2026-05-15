package com.thesisos.repository;

import com.thesisos.model.entity.Document;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface DocumentRepository extends JpaRepository<Document, UUID> {
    List<Document> findByProjectIdOrderByUploadedAtDesc(UUID projectId);
    Page<Document> findByProjectId(UUID projectId, Pageable pageable);
}
