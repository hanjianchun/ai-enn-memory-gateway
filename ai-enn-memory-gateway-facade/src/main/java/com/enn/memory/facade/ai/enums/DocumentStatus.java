package com.enn.memory.facade.ai.enums;

/**
 * Document processing status enum for RAG document management.
 */
public enum DocumentStatus {
    /**
     * Document uploaded, waiting for vectorization to start.
     */
    PENDING,

    /**
     * Document is currently being processed (parsing, chunking, vectorization).
     */
    PROCESSING,

    /**
     * Document processing completed successfully with vectors stored.
     */
    COMPLETED,

    /**
     * Document processing failed due to an error.
     */
    FAILED
}
