package com.thesisos.service;

import com.thesisos.model.dto.search.SearchResult;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SearchService {

    private final EntityManager em;

    public List<SearchResult> search(String query, UUID userId) {
        List<SearchResult> results = new ArrayList<>();
        String q = sanitizeQuery(query);

        results.addAll(searchProjects(q, userId));
        results.addAll(searchDocuments(q, userId));
        results.addAll(searchCitations(q, userId));
        results.addAll(searchBibliography(q, userId));
        results.addAll(searchQuestions(q, userId));

        results.sort((a, b) -> Double.compare(b.getRelevance(), a.getRelevance()));
        log.info("Busqueda '{}' para usuario {}: {} resultados", query, userId, results.size());
        return results;
    }

    private List<SearchResult> searchProjects(String query, UUID userId) {
        String sql = """
            SELECT p.id, p.title, p.description,
                   MATCH(p.title, p.description) AGAINST(?1 IN BOOLEAN MODE) AS score
            FROM projects p
            WHERE p.user_id = ?2 AND p.deleted_at IS NULL
              AND MATCH(p.title, p.description) AGAINST(?1 IN BOOLEAN MODE)
            ORDER BY score DESC LIMIT 10
            """;
        Query q = em.createNativeQuery(sql);
        q.setParameter(1, query);
        q.setParameter(2, userId.toString().replace("-", ""));
        return mapResults(q, "PROJECT", null);
    }

    private List<SearchResult> searchDocuments(String query, UUID userId) {
        String sql = """
            SELECT d.id, d.file_name,
                   SUBSTRING(d.extracted_text, 1, 300) AS snippet,
                   d.project_id,
                   MATCH(d.file_name, d.extracted_text) AGAINST(?1 IN BOOLEAN MODE) AS score
            FROM documents d
            JOIN projects p ON p.id = d.project_id
            WHERE p.user_id = ?2 AND d.deleted_at IS NULL AND p.deleted_at IS NULL
              AND MATCH(d.file_name, d.extracted_text) AGAINST(?1 IN BOOLEAN MODE)
            ORDER BY score DESC LIMIT 10
            """;
        Query q = em.createNativeQuery(sql);
        q.setParameter(1, query);
        q.setParameter(2, userId.toString().replace("-", ""));
        return mapResults(q, "DOCUMENT", null);
    }

    private List<SearchResult> searchCitations(String query, UUID userId) {
        String sql = """
            SELECT c.id,
                   SUBSTRING(c.formatted_apa, 1, 200) AS title,
                   SUBSTRING(c.formatted_ieee, 1, 200) AS snippet,
                   c.project_id,
                   MATCH(c.formatted_apa, c.formatted_ieee) AGAINST(?1 IN BOOLEAN MODE) AS score
            FROM citations c
            JOIN projects p ON p.id = c.project_id
            WHERE p.user_id = ?2 AND c.deleted_at IS NULL AND p.deleted_at IS NULL
              AND MATCH(c.formatted_apa, c.formatted_ieee) AGAINST(?1 IN BOOLEAN MODE)
            ORDER BY score DESC LIMIT 10
            """;
        Query q = em.createNativeQuery(sql);
        q.setParameter(1, query);
        q.setParameter(2, userId.toString().replace("-", ""));
        return mapResults(q, "CITATION", null);
    }

    private List<SearchResult> searchBibliography(String query, UUID userId) {
        String sql = """
            SELECT b.id, b.title,
                   SUBSTRING(CONCAT(COALESCE(b.authors,''), ' - ', COALESCE(b.journal,'')), 1, 300) AS snippet,
                   b.project_id,
                   MATCH(b.title, b.authors, b.journal) AGAINST(?1 IN BOOLEAN MODE) AS score
            FROM bibliography_entries b
            JOIN projects p ON p.id = b.project_id
            WHERE p.user_id = ?2 AND b.deleted_at IS NULL AND p.deleted_at IS NULL
              AND MATCH(b.title, b.authors, b.journal) AGAINST(?1 IN BOOLEAN MODE)
            ORDER BY score DESC LIMIT 10
            """;
        Query q = em.createNativeQuery(sql);
        q.setParameter(1, query);
        q.setParameter(2, userId.toString().replace("-", ""));
        return mapResults(q, "BIBLIOGRAPHY", null);
    }

    private List<SearchResult> searchQuestions(String query, UUID userId) {
        String sql = """
            SELECT rq.id,
                   SUBSTRING(rq.question_text, 1, 200) AS title,
                   rq.type AS snippet,
                   rq.project_id,
                   MATCH(rq.question_text) AGAINST(?1 IN BOOLEAN MODE) AS score
            FROM research_questions rq
            JOIN projects p ON p.id = rq.project_id
            WHERE p.user_id = ?2 AND rq.deleted_at IS NULL AND p.deleted_at IS NULL
              AND MATCH(rq.question_text) AGAINST(?1 IN BOOLEAN MODE)
            ORDER BY score DESC LIMIT 10
            """;
        Query q = em.createNativeQuery(sql);
        q.setParameter(1, query);
        q.setParameter(2, userId.toString().replace("-", ""));
        return mapResults(q, "QUESTION", null);
    }

    @SuppressWarnings("unchecked")
    private List<SearchResult> mapResults(Query query, String type, String defaultTitle) {
        List<SearchResult> results = new ArrayList<>();
        List<Object[]> rows = query.getResultList();
        for (Object[] row : rows) {
            UUID id = toUUID((String) row[0]);
            String title = row[1] != null ? (String) row[1] : defaultTitle;
            String snippet = row[2] != null ? (String) row[2] : "";
            UUID projectId = row[3] != null ? toUUID((String) row[3]) : null;
            double score = row[4] != null ? ((Number) row[4]).doubleValue() : 0;
            results.add(SearchResult.builder().id(id).type(type).title(title)
                    .snippet(snippet).projectId(projectId).relevance(score).build());
        }
        return results;
    }

    private UUID toUUID(String hex) {
        if (hex == null) return null;
        String uuid = hex.replaceAll(
            "(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})", "$1-$2-$3-$4-$5");
        return UUID.fromString(uuid);
    }

    private String sanitizeQuery(String query) {
        return query.replaceAll("[+\\-<>()~*@\"]", " ").trim();
    }
}
