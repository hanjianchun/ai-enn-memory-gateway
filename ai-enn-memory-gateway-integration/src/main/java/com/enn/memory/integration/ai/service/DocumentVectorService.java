package com.enn.memory.integration.ai.service;

import com.enn.memory.integration.ai.entity.DocumentChunk;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Document Vector Service
 *
 * This service handles document chunking and vectorization using Spring AI components.
 * It splits large documents into manageable chunks and generates embeddings for each chunk.
 */
@Slf4j
@Service
public class DocumentVectorService {

    private final EmbeddingModel embeddingModel;

    public DocumentVectorService(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    /**
     * Chunk text into smaller pieces for vectorization
     *
     * @param text The full text to chunk
     * @param chunkSize The maximum size of each chunk
     * @param overlap The number of characters to overlap between chunks
     * @return List of text strings representing chunks
     */
    public List<String> chunkText(String text, int chunkSize, int overlap) {
        log.info("Chunking text of length {} into chunks of size {} with {} overlap", text.length(), chunkSize, overlap);

        List<String> chunks = new ArrayList<>();

        if (text == null || text.isEmpty()) {
            log.warn("Empty text provided, returning empty chunk list");
            return chunks;
        }

        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + chunkSize, text.length());
            String chunk = text.substring(start, end);
            chunks.add(chunk);

            if (end >= text.length()) {
                break;
            }

            start = end - overlap;
        }

        log.info("Created {} chunks from text", chunks.size());
        return chunks;
    }

    /**
     * Vectorize a list of text chunks using the embedding model
     *
     * @param chunks List of text chunks to vectorize
     * @return List of DocumentChunk with embeddings
     */
    public List<DocumentChunk> vectorizeChunks(List<String> chunks) {
        log.info("Vectorizing {} chunks", chunks.size());

        List<DocumentChunk> documentChunks = new ArrayList<>();

        if (chunks == null || chunks.isEmpty()) {
            log.warn("No chunks to vectorize, returning empty list");
            return documentChunks;
        }

        // Embed all chunks
        EmbeddingResponse response = embeddingModel.embedForResponse(chunks);

        List<float[]> embeddings = response.getResults().stream()
                .map(result -> result.getOutput())
                .toList();

        // Create DocumentChunk objects with embeddings
        for (int i = 0; i < chunks.size(); i++) {
            DocumentChunk chunk = DocumentChunk.builder()
                    .id(UUID.randomUUID().toString())
                    .content(chunks.get(i))
                    .chunkIndex(i)
                    .embedding(embeddings.get(i))
                    .build();

            documentChunks.add(chunk);
        }

        log.info("Successfully vectorized {} chunks", documentChunks.size());
        return documentChunks;
    }

    /**
     * Vectorize a single text chunk
     *
     * @param text The text to vectorize
     * @return The embedding vector
     */
    public float[] vectorizeText(String text) {
        log.debug("Vectorizing single text chunk");
        float[] embedding = embeddingModel.embed(text);
        log.debug("Generated embedding with {} dimensions", embedding.length);
        return embedding;
    }

    /**
     * Create DocumentChunk objects with metadata for a document
     *
     * @param documentId The ID of the document
     * @param documentName The name of the document
     * @param chunks The list of text chunks with embeddings
     * @return List of DocumentChunk with metadata
     */
    public List<DocumentChunk> createDocumentChunks(Long documentId, String documentName, List<DocumentChunk> chunks) {
        List<DocumentChunk> documentChunks = new ArrayList<>();

        for (DocumentChunk chunk : chunks) {
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("documentId", documentId);
            metadata.put("documentName", documentName);
            metadata.put("chunkIndex", chunk.getChunkIndex());

            chunk.setDocumentId(documentId);
            chunk.setMetadata(metadata);

            documentChunks.add(chunk);
        }

        return documentChunks;
    }
}
