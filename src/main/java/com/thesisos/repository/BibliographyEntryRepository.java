package com.thesisos.repository;

import com.thesisos.model.entity.BibliographyEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface BibliographyEntryRepository extends JpaRepository<BibliographyEntry, UUID> {
    List<BibliographyEntry> findByProjectIdOrderByCreatedAtDesc(UUID projectId);
}
