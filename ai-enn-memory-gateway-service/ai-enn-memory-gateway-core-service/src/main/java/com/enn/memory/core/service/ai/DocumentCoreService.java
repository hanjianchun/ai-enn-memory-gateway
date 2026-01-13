package com.enn.memory.core.service.ai;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.enn.memory.dal.mapper.DocumentMapper;
import com.enn.memory.dal.po.DocumentPO;
import com.enn.memory.facade.ai.dto.DocumentListResponse;
import com.enn.memory.facade.ai.dto.DocumentResponse;
import com.enn.memory.facade.ai.dto.UploadDocumentRequest;
import com.enn.memory.facade.ai.enums.DocumentStatus;
import com.enn.memory.integration.ai.service.DocumentParseService;
import com.enn.memory.integration.ai.service.DocumentStorageService;
import com.enn.memory.integration.ai.service.DocumentVectorService;
import com.enn.memory.integration.ai.service.VectorStoreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Core service for document management using MyBatis-Plus.
 * Handles uploading, listing, and deleting documents for RAG.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentCoreService {

    private final DocumentMapper documentMapper;
    private final DocumentStorageService documentStorageService;
    private final DocumentParseService documentParseService;
    private final DocumentVectorService documentVectorService;
    private final VectorStoreService vectorStoreService;

    @Value("${memory.document.chunk-size:512}")
    private int chunkSize;

    @Value("${memory.document.chunk-overlap:200}")
    private int chunkOverlap;

    /**
     * Uploads a document to storage and saves metadata to database.
     *
     * @param request the upload request containing file
     * @return document response with metadata
     * @throws IOException if file storage fails
     * @throws IllegalArgumentException if file validation fails
     */
    @Transactional
    public DocumentResponse uploadDocument(UploadDocumentRequest request) throws IOException {
        var file = request.getFile();
        String fileName = request.getFileNameToUse();

        log.info("Uploading document: {}, size: {}", fileName, file.getSize());

        // Validate file support
        if (!documentStorageService.isFileTypeSupported(fileName)) {
            throw new IllegalArgumentException(
                String.format("Unsupported file type: %s", documentStorageService.getFileType(fileName))
            );
        }

        if (!documentStorageService.isFileSizeValid(file.getSize())) {
            throw new IllegalArgumentException(
                String.format("File size exceeds limit of %d MB", documentStorageService.getMaxFileSizeBytes() / (1024 * 1024))
            );
        }

        // Save file to storage
        String filePath = documentStorageService.saveFile(file, fileName);

        // Get file type
        String fileType = documentStorageService.getFileType(fileName);

        // Create document PO (MyBatis-Plus BaseMapper provides insert)
        DocumentPO documentPO = DocumentPO.builder()
                .fileName(fileName)
                .filePath(filePath)
                .fileType(fileType.toUpperCase())
                .fileSize(file.getSize())
                .chunkCount(0)
                .status(DocumentStatus.PENDING.name())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // Save to database using MyBatis-Plus insert
        documentMapper.insert(documentPO);

        // Trigger async vectorization
        vectorizeDocumentAsync(documentPO.getId());

        log.info("Document uploaded successfully: id={}, fileName={}", documentPO.getId(), fileName);

        return convertToResponse(documentPO);
    }

    /**
     * Lists documents with optional status filter and pagination.
     *
     * @param status   optional status filter (null for all)
     * @param page     page number (0-based)
     * @param size     page size
     * @return document list response with pagination info
     */
    @Transactional(readOnly = true)
    public DocumentListResponse listDocuments(String status, int page, int size) {
        String statusValue = (status != null && !status.isEmpty()) ? status.toUpperCase() : null;

        // Build LambdaQueryWrapper for filtering and ordering
        LambdaQueryWrapper<DocumentPO> queryWrapper = new LambdaQueryWrapper<>();
        if (statusValue != null) {
            queryWrapper.eq(DocumentPO::getStatus, statusValue);
        }
        queryWrapper.orderByDesc(DocumentPO::getCreatedAt);

        // Use MyBatis-Plus Page for pagination
        IPage<DocumentPO> pageResult = documentMapper.selectPage(
            new Page<>(page, size),
            queryWrapper
        );

        // Convert to response
        var responseList = pageResult.getRecords().stream()
                .map(this::convertToResponse)
                .toList();

        return DocumentListResponse.builder()
                .documents(responseList)
                .total((int) pageResult.getTotal())
                .page(page)
                .size(size)
                .build();
    }

    /**
     * Gets document by ID.
     *
     * @param id document ID
     * @return document response
     * @throws IllegalArgumentException if document not found
     */
    @Transactional(readOnly = true)
    public DocumentResponse getDocument(Long id) {
        DocumentPO document = documentMapper.selectById(id);
        if (document == null) {
            throw new IllegalArgumentException("Document not found with id: " + id);
        }
        return convertToResponse(document);
    }

    /**
     * Deletes a document by ID (including file from disk).
     *
     * @param id document ID
     * @throws IOException if file deletion fails
     * @throws IllegalArgumentException if document not found
     */
    @Transactional
    public void deleteDocument(Long id) throws IOException {
        DocumentPO document = documentMapper.selectById(id);
        if (document == null) {
            throw new IllegalArgumentException("Document not found with id: " + id);
        }

        // Delete file from storage
        documentStorageService.deleteFile(document.getFilePath());

        // Delete from database using MyBatis-Plus deleteById
        documentMapper.deleteById(id);

        log.info("Document deleted successfully: id={}, fileName={}", id, document.getFileName());
    }

    /**
     * Updates document status using MyBatis-Plus LambdaUpdateWrapper.
     *
     * @param id     document ID
     * @param status new status
     * @return whether update was successful
     */
    @Transactional
    public boolean updateDocumentStatus(Long id, DocumentStatus status) {
        LambdaUpdateWrapper<DocumentPO> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(DocumentPO::getId, id)
                    .set(DocumentPO::getStatus, status.name())
                    .set(DocumentPO::getUpdatedAt, LocalDateTime.now());
        return documentMapper.update(null, updateWrapper) > 0;
    }

    /**
     * Updates document chunk count using MyBatis-Plus LambdaUpdateWrapper.
     *
     * @param id         document ID
     * @param chunkCount new chunk count
     * @return whether update was successful
     */
    @Transactional
    public boolean updateDocumentChunkCount(Long id, Integer chunkCount) {
        LambdaUpdateWrapper<DocumentPO> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(DocumentPO::getId, id)
                    .set(DocumentPO::getChunkCount, chunkCount)
                    .set(DocumentPO::getUpdatedAt, LocalDateTime.now());
        return documentMapper.update(null, updateWrapper) > 0;
    }

    /**
     * Converts DocumentPO to DocumentResponse.
     *
     * @param po the document PO
     * @return document response
     */
    private DocumentResponse convertToResponse(DocumentPO po) {
        DocumentStatus status = DocumentStatus.valueOf(po.getStatus());
        return DocumentResponse.builder()
                .id(po.getId())
                .fileName(po.getFileName())
                .fileType(po.getFileType())
                .fileSize(po.getFileSize())
                .chunkCount(po.getChunkCount())
                .status(status)
                .createdAt(po.getCreatedAt())
                .build();
    }

    /**
     * Triggers async document vectorization.
     *
     * @param documentId the document ID to vectorize
     */
    @Async
    @Transactional
    public void vectorizeDocumentAsync(Long documentId) {
        log.info("Starting async vectorization for documentId: {}", documentId);

        try {
            // Update status to PROCESSING
            updateDocumentStatus(documentId, DocumentStatus.PROCESSING);
            log.info("Document status updated to PROCESSING for documentId: {}", documentId);

            // Fetch document from database
            DocumentPO document = documentMapper.selectById(documentId);
            if (document == null) {
                throw new RuntimeException("Document not found with id: " + documentId);
            }

            // Parse document to extract text
            File file = new File(document.getFilePath());
            String text = documentParseService.extractText(file);
            log.info("Extracted {} characters from documentId: {}", text.length(), documentId);

            if (text == null || text.trim().isEmpty()) {
                throw new RuntimeException("Extracted text is empty for documentId: " + documentId);
            }

            // Chunk the text
            var chunks = documentVectorService.chunkText(text, chunkSize, chunkOverlap);
            log.info("Created {} chunks from documentId: {}", chunks.size(), documentId);

            // Vectorize chunks
            var documentChunks = documentVectorService.vectorizeChunks(chunks);
            documentChunks = documentVectorService.createDocumentChunks(
                documentId, document.getFileName(), documentChunks);

            // Store vectors in vector store
            vectorStoreService.storeVectors(documentChunks);
            log.info("Stored {} vectors in vector store for documentId: {}", documentChunks.size(), documentId);

            // Update document status to COMPLETED and set chunk count
            updateDocumentStatus(documentId, DocumentStatus.COMPLETED);
            updateDocumentChunkCount(documentId, chunks.size());

            log.info("Vectorization completed successfully for documentId: {}, chunks: {}", documentId, chunks.size());

        } catch (Exception e) {
            log.error("Vectorization failed for documentId: {}", documentId, e);
            // Update status to FAILED
            updateDocumentStatus(documentId, DocumentStatus.FAILED);
        }
    }
}
