package com.thesisos.repository;

import com.thesisos.model.entity.AiConversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.UUID;

public interface AiConversationRepository extends JpaRepository<AiConversation, UUID> {
    @Query("SELECT a FROM AiConversation a WHERE a.project.id = :projectId AND a.deletedAt IS NULL ORDER BY a.createdAt ASC")
    List<AiConversation> findActiveByProjectId(@Param("projectId") UUID projectId);
}
