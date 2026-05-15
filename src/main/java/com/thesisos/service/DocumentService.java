package com.thesisos.service;

import com.thesisos.exception.BadRequestException;
import com.thesisos.exception.ResourceNotFoundException;
import com.thesisos.mapper.DocumentMapper;
import com.thesisos.model.dto.document.DocumentResponse;
import com.thesisos.model.entity.Document;
import com.thesisos.model.entity.DocumentVersion;
import com.thesisos.model.entity.Project;
import com.thesisos.repository.DocumentRepository;
import com.thesisos.repository.DocumentVersionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final DocumentVersionRepository documentVersionRepository;
    private final ProjectService projectService;
    private final FileStorageService fileStorageService;
    private final DocumentMapper documentMapper;

    @Cacheable(value = "documents", key = "#projectId")
    public List<DocumentResponse> getByProject(UUID projectId, UUID userId) {
        projectService.findProjectForUser(projectId, userId);
        return documentRepository.findByProjectIdOrderByUploadedAtDesc(projectId)
                .stream()
                .map(documentMapper::toResponse)
                .toList();
    }

    @Transactional
    @CacheEvict(value = "documents", allEntries = true)
    public DocumentResponse upload(UUID projectId, MultipartFile file, UUID userId) {
        if (file.isEmpty()) {
            throw new BadRequestException("El archivo esta vacio");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.equals("application/pdf")) {
            throw new BadRequestException("Solo se permiten archivos PDF");
        }

        Project project = projectService.findProjectForUser(projectId, userId);
        String storedName = fileStorageService.storeFile(file);

        Document document = Document.builder()
                .project(project)
                .fileName(file.getOriginalFilename())
                .filePath(storedName)
                .build();

        document = documentRepository.save(document);

        DocumentVersion version = DocumentVersion.builder()
                .document(document).versionNumber(1)
                .filePath(storedName).fileSize(file.getSize())
                .changesSummary("Version inicial").build();
        documentVersionRepository.save(version);

        extractTextAsync(document.getId(), file);
        log.info("PDF subido: {} al proyecto {}", file.getOriginalFilename(), projectId);
        return documentMapper.toResponse(document);
    }

    @Async("taskExecutor")
    @Transactional
    public void extractTextAsync(UUID documentId, MultipartFile file) {
        try {
            String text = extractPdfText(file);
            Document doc = documentRepository.findById(documentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Documento", documentId));
            doc.setExtractedText(text);
            documentRepository.save(doc);
            log.debug("Texto extraido de documento: {}", documentId);
        } catch (Exception e) {
            log.error("Error extrayendo texto del PDF {}: {}", documentId, e.getMessage());
        }
    }

    @Transactional
    @CacheEvict(value = "documents", allEntries = true)
    public void softDelete(UUID documentId, UUID userId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Documento", documentId));

        if (!document.getProject().getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Documento", documentId);
        }

        document.setDeletedAt(LocalDateTime.now());
        documentRepository.save(document);
        log.info("Documento eliminado (soft): {}", documentId);
    }

    public Document findById(UUID documentId) {
        return documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Documento", documentId));
    }

    private String extractPdfText(MultipartFile file) {
        try (PDDocument pdf = Loader.loadPDF(file.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(pdf);
        } catch (IOException e) {
            log.error("Error al extraer texto del PDF", e);
            throw new BadRequestException("Error al extraer texto del PDF");
        }
    }
}
