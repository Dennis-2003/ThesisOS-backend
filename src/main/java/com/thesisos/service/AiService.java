package com.thesisos.service;

import com.thesisos.config.AnthropicConfig;
import com.thesisos.exception.BadRequestException;
import com.thesisos.model.dto.ai.ChatResponse;
import com.thesisos.model.dto.ai.SummaryResponse;
import com.thesisos.model.entity.AiConversation;
import com.thesisos.model.entity.Document;
import com.thesisos.model.entity.Project;
import com.thesisos.repository.AiConversationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiService {

    private final WebClient anthropicWebClient;
    private final AnthropicConfig anthropicConfig;
    private final ProjectService projectService;
    private final DocumentService documentService;
    private final AiConversationRepository conversationRepository;
    private static final ParameterizedTypeReference<Map<String, Object>> ANTHROPIC_RESPONSE_TYPE =
            new ParameterizedTypeReference<>() {};

    @Transactional
    public ChatResponse chat(UUID projectId, String message, UUID userId) {
        Project project = projectService.findProjectForUser(projectId, userId);

        List<AiConversation> history = conversationRepository.findActiveByProjectId(projectId);
        StringBuilder prompt = new StringBuilder();
        prompt.append("Contexto del proyecto: ").append(project.getTitle()).append("\n\n");
        for (AiConversation msg : history) {
            prompt.append(msg.getRole()).append(": ").append(msg.getContent()).append("\n");
        }
        prompt.append("user: ").append(message);

        String reply = callAnthropicWithRetry(prompt.toString());

        conversationRepository.save(AiConversation.builder()
                .project(project).role("user").content(message).build());
        conversationRepository.save(AiConversation.builder()
                .project(project).role("assistant").content(reply).build());

        log.info("Chat IA en proyecto {}: {} caracteres de respuesta", projectId, reply.length());
        return new ChatResponse(reply);
    }

    public List<String> suggestCitations(UUID projectId, UUID userId) {
        projectService.findProjectForUser(projectId, userId);
        List<Document> docs = projectService.findProjectForUser(projectId, userId).getDocuments();

        StringBuilder promptBuilder = new StringBuilder("Extrae las referencias bibliograficas en formato APA de los siguientes textos academicos:\n\n");
        for (Document doc : docs) {
            if (doc.getExtractedText() != null) {
                String text = doc.getExtractedText();
                promptBuilder.append("--- ").append(doc.getFileName()).append(" ---\n");
                promptBuilder.append(text, 0, Math.min(text.length(), 3000)).append("\n\n");
            }
        }

        String response = callAnthropicWithRetry(promptBuilder.toString());
        log.info("Citas sugeridas para proyecto: {}", projectId);
        return List.of(response.split("\n"));
    }

    public SummaryResponse summarize(UUID documentId, UUID userId) {
        Document document = documentService.findById(documentId);
        if (!document.getProject().getUser().getId().equals(userId)) {
            throw new BadRequestException("Acceso denegado al documento");
        }

        String text = document.getExtractedText();
        if (text == null || text.isBlank()) {
            throw new BadRequestException("El documento no tiene texto extraido aun. Espera a que termine el procesamiento.");
        }

        String prompt = "Resume el siguiente texto academico y extrae los puntos clave.\n"
                + "Responde en este formato:\nRESUMEN:\n...\nPUNTOS CLAVE:\n- ...\n\n"
                + "Texto:\n" + text.substring(0, Math.min(text.length(), 15000));

        String response = callAnthropicWithRetry(prompt);
        String[] parts = response.split("PUNTOS CLAVE:", 2);
        String summary = parts[0].replace("RESUMEN:", "").trim();
        String keyPoints = parts.length > 1 ? parts[1].trim() : "";

        log.info("Resumen generado para documento: {}", documentId);
        return SummaryResponse.builder().summary(summary).keyPoints(keyPoints).build();
    }

    @Retryable(
            retryFor = {Exception.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000, multiplier = 2))
    public String callAnthropicWithRetry(String prompt) {
        return callAnthropic(prompt);
    }

    private String callAnthropic(String prompt) {
        Map<String, Object> requestBody = Map.of(
                "model", anthropicConfig.getModel(),
                "max_tokens", anthropicConfig.getMaxTokens(),
                "messages", List.of(Map.of("role", "user", "content", prompt))
        );

        try {
            Map<String, Object> response = anthropicWebClient.post()
                    .uri("/messages")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(ANTHROPIC_RESPONSE_TYPE)
                    .timeout(Duration.ofMillis(anthropicConfig.getTimeout()))
                    .block();

            if (response != null && response.containsKey("content")) {
                Object contentValue = response.get("content");
                if (contentValue instanceof List<?> content
                        && !content.isEmpty()
                        && content.get(0) instanceof Map<?, ?> firstContentBlock) {
                    Object textValue = firstContentBlock.get("text");
                    if (textValue instanceof String text) {
                        return text;
                    }
                }
            }
            log.warn("Respuesta inesperada de Anthropic API: {}", response);
            return "Lo siento, no pude procesar la solicitud.";
        } catch (Exception e) {
            log.error("Error al llamar a Anthropic API: {}", e.getMessage());
            throw new RuntimeException("Error al comunicarse con la IA: " + e.getMessage());
        }
    }
}
