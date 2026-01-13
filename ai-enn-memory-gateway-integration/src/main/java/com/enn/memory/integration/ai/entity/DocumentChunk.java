package com.enn.memory.integration.ai.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Document Chunk Entity
 *
 * Represents a chunk of document content that has been processed for vectorization.
 * Each chunk contains the text content, metadata about the document and chunk,
 * and optionally the embedding vector.
 *
 * This entity is used internally for document processing and vectorization.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentChunk {

    /**
     * Unique identifier for the chunk
     */
    private String id;

    /**
     * ID of the document this chunk belongs to
     */
    private Long documentId;

    /**
     * The text content of this chunk
     */
    private String content;

    /**
     * Index of the chunk within the document (0-based)
     */
    private Integer chunkIndex;

    /**
     * Metadata about the chunk (document name, file type, etc.)
     */
    private Map<String, Object> metadata;

    /**
     * The embedding vector for this chunk (may be null if not yet vectorized)
     */
    private float[] embedding;
}
