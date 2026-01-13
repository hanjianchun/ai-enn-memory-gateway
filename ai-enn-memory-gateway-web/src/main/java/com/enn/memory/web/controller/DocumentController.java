package com.enn.memory.web.controller;

import com.enn.memory.common.result.Result;
import com.enn.memory.core.service.ai.DocumentCoreService;
import com.enn.memory.facade.ai.dto.DocumentListResponse;
import com.enn.memory.facade.ai.dto.DocumentResponse;
import com.enn.memory.facade.ai.dto.UploadDocumentRequest;
import com.enn.memory.facade.ai.enums.DocumentStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * Document Controller - Document Management API for RAG
 *
 * Provides REST API for uploading, listing, and deleting documents
 * that are used in the RAG (Retrieval-Augmented Generation) system.
 */
@Slf4j
@RestController
@RequestMapping("/v1/documents")
@Tag(name = "Document Management", description = "Document management API for RAG")
@Validated
public class DocumentController {

    @Autowired
    private DocumentCoreService documentCoreService;

    /**
     * Upload a document for RAG processing.
     *
     * @param file   the file to upload
     * @param fileName optional custom file name
     * @return document response with metadata
     */
    @PostMapping("/upload")
    @Operation(
        summary = "Upload a document",
        description = "Upload a document (PDF, TXT, MD, DOCX) for RAG processing. " +
            "File size must be less than 10MB."
    )
    public Result<DocumentResponse> uploadDocument(
            @Parameter(description = "Document file (max 10MB)")
            @RequestParam("file") MultipartFile file,
            @Parameter(description = "Optional custom file name")
            @RequestParam(value = "fileName", required = false) String fileName) throws IOException {

        log.info("Document upload request - file: {}, size: {}", fileName, file.getSize());

        UploadDocumentRequest request = new UploadDocumentRequest();
        request.setFile(file);
        if (fileName != null && !fileName.trim().isEmpty()) {
            request.setFileName(fileName);
        }

        DocumentResponse response = documentCoreService.uploadDocument(request);
        log.info("Document uploaded successfully - id: {}, fileName: {}", response.getId(), response.getFileName());

        return Result.success(response);
    }

    /**
     * List all documents with optional filtering and pagination.
     *
     * @param status optional status filter (PENDING, PROCESSING, COMPLETED, FAILED)
     * @param page   page number (0-based, default 0)
     * @param size   page size (default 20)
     * @return document list with pagination info
     */
    @GetMapping
    @Operation(
        summary = "List documents",
        description = "List all uploaded documents with optional status filtering and pagination"
    )
    public Result<DocumentListResponse> listDocuments(
            @Parameter(description = "Filter by document status")
            @RequestParam(value = "status", required = false) String status,
            @Parameter(description = "Page number (0-based)")
            @RequestParam(value = "page", defaultValue = "0") int page,
            @Parameter(description = "Page size")
            @RequestParam(value = "size", defaultValue = "20") int size) {

        log.info("Document list request - status: {}, page: {}, size: {}", status, page, size);

        DocumentListResponse response = documentCoreService.listDocuments(status, page, size);
        log.info("Document list returned - total: {}, page: {}, items: {}",
            response.getTotal(), page, response.getDocuments().size());

        return Result.success(response);
    }

    /**
     * Get document by ID.
     *
     * @param id document ID
     * @return document details
     */
    @GetMapping("/{id}")
    @Operation(
        summary = "Get document by ID",
        description = "Get detailed information about a specific document"
    )
    public Result<DocumentResponse> getDocument(
            @Parameter(description = "Document ID")
            @PathVariable Long id) {

        log.info("Get document request - id: {}", id);
        DocumentResponse response = documentCoreService.getDocument(id);
        return Result.success(response);
    }

    /**
     * Delete a document by ID.
     *
     * @param id document ID
     * @return success message
     */
    @DeleteMapping("/{id}")
    @Operation(
        summary = "Delete a document",
        description = "Delete a document and its associated file from storage"
    )
    public Result<Void> deleteDocument(
            @Parameter(description = "Document ID")
            @PathVariable Long id) throws IOException {

        log.info("Delete document request - id: {}", id);
        documentCoreService.deleteDocument(id);
        log.info("Document deleted successfully - id: {}", id);

        return Result.success();
    }

    /**
     * Exception handler for file size exceeded error (413).
     *
     * @param ex the MaxUploadSizeExceededException
     * @return error response
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Result<Void> handleMaxUploadSizeExceeded(MaxUploadSizeExceededException ex) {
        log.warn("File size exceeded: {}", ex.getMessage());
        return Result.fail(HttpStatus.PAYLOAD_TOO_LARGE.value(),
            "File size exceeds maximum allowed limit of 10MB");
    }

    /**
     * Exception handler for unsupported file type error (400).
     *
     * @param ex the IllegalArgumentException for unsupported file type
     * @return error response
     */
    @ExceptionHandler({IllegalArgumentException.class})
    public Result<Void> handleIllegalArgumentException(IllegalArgumentException ex) {
        log.warn("Illegal argument: {}", ex.getMessage());
        String message = ex.getMessage();
        if (message.contains("Unsupported file type")) {
            return Result.fail(HttpStatus.BAD_REQUEST.value(),
                "Unsupported file type. Supported types: PDF, TXT, MD, DOCX");
        } else if (message.contains("exceeds limit")) {
            return Result.fail(HttpStatus.BAD_REQUEST.value(), message);
        } else if (message.contains("not found")) {
            return Result.fail(HttpStatus.NOT_FOUND.value(), message);
        }
        return Result.fail(HttpStatus.BAD_REQUEST.value(), message);
    }

    /**
     * Exception handler for IOException (file operations).
     *
     * @param ex the IOException
     * @return error response
     */
    @ExceptionHandler(IOException.class)
    public Result<Void> handleIOException(IOException ex) {
        log.error("IO error: {}", ex.getMessage(), ex);
        return Result.fail(HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "Failed to process file: " + ex.getMessage());
    }

    /**
     * Global exception handler.
     *
     * @param ex the exception
     * @return error response
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception ex) {
        log.error("Unexpected error: {}", ex.getMessage(), ex);
        return Result.fail(HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "Internal server error: " + ex.getMessage());
    }
}
