package com.enn.memory.facade.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a source document chunk that contributed to a RAG answer.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentSource {

    /**
     * Document ID.
     */
    private Long documentId;

    /**
     * Document file name.
     */
    private String documentName;

    /**
     * Chunk ID (unique identifier for the chunk within the document).
     */
    private String chunkId;

    /**
     * Content of the document chunk (truncated snippet for display).
     */
    private String chunkContent;

    /**
     * Similarity score (0.0 to 1.0) indicating how relevant this chunk was.
     * Higher values indicate better relevance.
     */
    private Double similarity;
}
