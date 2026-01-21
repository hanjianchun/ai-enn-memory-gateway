package com.enn.memory.integration.ai.service;

import com.enn.memory.integration.ai.entity.DocumentChunk;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Vector Store Service
 *
 * This service handles vector storage and retrieval operations using Spring AI VectorStore.
 * It stores document chunks with embeddings and performs semantic search.
 */
@Slf4j
@Service
public class VectorStoreService {

    private final VectorStore vectorStore;

    public VectorStoreService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    /**
     * Store document chunks in the vector store
     *
     * @param chunks List of document chunks with embeddings and metadata
     */
    public void storeVectors(List<DocumentChunk> chunks) {
        log.info("Storing {} chunks in vector store", chunks.size());

        if (chunks == null || chunks.isEmpty()) {
            log.warn("No chunks to store");
            return;
        }

        // Convert DocumentChunk entities to Spring AI Document format
        List<Document> documents = chunks.stream()
                .map(this::toDocument)
                .collect(Collectors.toList());

        // Store in vector store
        vectorStore.add(documents);

        log.info("Successfully stored {} chunks in vector store", chunks.size());
    }

    /**
     * Search for similar vectors based on a query
     *
     * @param query The query text to search for
     * @param topK The number of top results to return
     * @return List of similar document chunks with similarity scores
     */
    public List<DocumentChunk> searchVectors(String query, int topK) {
        log.info("Searching vectors for query: {}, topK: {}", query, topK);

        // Build search request
        SearchRequest request = SearchRequest.builder().query(query)
                .topK(topK).build();

        // Perform search
        List<Document> results = vectorStore.similaritySearch(request);

        // Convert results to DocumentChunk format
        List<DocumentChunk> chunks = results.stream()
                .map(this::toDocumentChunk)
                .collect(Collectors.toList());

        log.info("Found {} similar chunks", chunks.size());
        return chunks;
    }

    /**
     * Search for similar vectors based on a query, filtered by metadata
     *
     * @param query The query text to search for
     * @param topK The number of top results to return
     * @param filterExpression Optional filter expression for metadata filtering
     * @return List of similar document chunks with similarity scores
     */
    public List<DocumentChunk> searchVectors(String query, int topK, String filterExpression) {
        log.info("Searching vectors for query: {}, topK: {}, filter: {}", query, topK, filterExpression);

        // Build search request
        SearchRequest.Builder requestBuilder = SearchRequest.builder()
                .query(query)
                .topK(topK);

        if (filterExpression != null && !filterExpression.isEmpty()) {
            requestBuilder.filterExpression(filterExpression);
        }

        // Perform search
        List<Document> results = vectorStore.similaritySearch(requestBuilder.build());

        // Convert results to DocumentChunk format
        List<DocumentChunk> chunks = results.stream()
                .map(this::toDocumentChunk)
                .collect(Collectors.toList());

        log.info("Found {} similar chunks", chunks.size());
        return chunks;
    }

    /**
     * Delete all vectors for a specific document from the vector store
     *
     * @param documentId The ID of the document
     */
    public void deleteDocumentVectors(Long documentId) {
        log.info("Deleting vectors for documentId: {}", documentId);

        try {
            // Spring AI VectorStore doesn't have a direct delete by filter method
            // We'll need to track this differently or implement a custom approach
            // For now, this is a placeholder for future implementation
            log.warn("Delete by documentId not yet implemented - documentId: {}", documentId);
        } catch (Exception e) {
            log.error("Error deleting vectors for documentId: {}", documentId, e);
            throw new RuntimeException("Failed to delete document vectors", e);
        }
    }

    /**
     * Check if the vector store has any documents
     *
     * @return true if the vector store has documents, false otherwise
     */
    public boolean hasDocuments() {
        try {
            // Try a simple search to check if vector store is populated
            List<Document> results = vectorStore.similaritySearch(SearchRequest.builder().query("test").topK(1).build());
            return !results.isEmpty();
        } catch (Exception e) {
            log.error("Error checking if vector store has documents", e);
            return false;
        }
    }

    /**
     * Convert DocumentChunk to Spring AI Document
     *
     * @param chunk The DocumentChunk to convert
     * @return Spring AI Document
     */
    private Document toDocument(DocumentChunk chunk) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("id", chunk.getId());
        metadata.put("documentId", chunk.getDocumentId());
        metadata.put("chunkIndex", chunk.getChunkIndex());

        if (chunk.getMetadata() != null) {
            metadata.putAll(chunk.getMetadata());
        }

        return new Document(chunk.getId(), chunk.getContent(), metadata);
    }

    /**
     * Convert Spring AI Document to DocumentChunk
     *
     * @param document The Spring AI Document to convert
     * @return DocumentChunk
     */
    private DocumentChunk toDocumentChunk(Document document) {
        Map<String, Object> docMetadata = document.getMetadata();

        Long documentId = docMetadata.containsKey("documentId") ?
                ((Number) docMetadata.get("documentId")).longValue() : null;

        Integer chunkIndex = docMetadata.containsKey("chunkIndex") ?
                ((Number) docMetadata.get("chunkIndex")).intValue() : null;

        return DocumentChunk.builder()
                .id(document.getId())
                .content(document.getText())
                .documentId(documentId)
                .chunkIndex(chunkIndex)
                .metadata(docMetadata)
                .build();
    }
}
