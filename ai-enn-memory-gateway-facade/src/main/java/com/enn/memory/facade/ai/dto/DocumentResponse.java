package com.enn.memory.facade.ai.dto;

import com.enn.memory.facade.ai.enums.DocumentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO containing document metadata for RAG processing.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentResponse {

    /**
     * Document ID.
     */
    private Long id;

    /**
     * Original file name.
     */
    private String fileName;

    /**
     * File type (PDF, TXT, MD, DOCX, etc.).
     */
    private String fileType;

    /**
     * File size in bytes.
     */
    private Long fileSize;

    /**
     * Number of document chunks created during vectorization.
     */
    private Integer chunkCount;

    /**
     * Current processing status (PENDING, PROCESSING, COMPLETED, FAILED).
     */
    private DocumentStatus status;

    /**
     * Document creation timestamp.
     */
    private LocalDateTime createdAt;
}
