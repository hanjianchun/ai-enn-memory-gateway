package com.enn.memory.facade.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO for listing documents with pagination.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentListResponse {

    /**
     * List of documents.
     */
    private List<DocumentResponse> documents;

    /**
     * Total number of documents matching the query.
     */
    private Integer total;

    /**
     * Current page number (0-based).
     */
    private Integer page;

    /**
     * Number of items per page.
     */
    private Integer size;

    /**
     * Total number of pages.
     */
    public Integer getTotalPages() {
        if (size == null || size == 0 || total == null || total == 0) {
            return 0;
        }
        return (total + size - 1) / size;
    }
}
