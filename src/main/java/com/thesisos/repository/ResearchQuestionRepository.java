package com.thesisos.repository;

import com.thesisos.model.entity.ResearchQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ResearchQuestionRepository extends JpaRepository<ResearchQuestion, UUID> {
    List<ResearchQuestion> findByProjectIdOrderBySortOrder(UUID projectId);
}
