package com.enn.memory.facade.service;

import com.enn.memory.facade.dto.MemoryRecordDTO;
import com.enn.memory.common.result.PageResponse;

/**
 * Memory Record Service Interface
 *
 * <p>This interface defines the contract for memory record operations.
 * It is placed in the facade layer so both service implementation (biz-service)
 * and external integrations (integration) can depend on it without creating
 * circular dependencies.
 *
 * <p>Lifecycle:</p>
 * <ul>
 *   <li>Interface defined here in facade (shared interface)</li>
 *   <li>Implementation in biz-service layer</li>
 *   <li>Used by integration layer MCP tools</li>
 * </ul>
 *
 * @since 1.0.0
 */
public interface MemoryRecordService {

    /**
     * Create a new memory record.
     *
     * @param content The content of the memory record
     * @param timestamp Creation timestamp
     * @return The created memory record DTO
     */
    MemoryRecordDTO create(String content, java.time.LocalDateTime timestamp);

    /**
     * Get a memory record by its ID.
     *
     * @param id The unique identifier of the memory record
     * @return The memory record DTO
     * @throws com.enn.memory.common.exception.DataNotFoundException if record does not exist
     */
    MemoryRecordDTO getById(Long id);

    /**
     * Update an existing memory record.
     *
     * @param id The unique identifier of the memory record
     * @param content The updated content
     * @return The updated memory record DTO
     * @throws com.enn.memory.common.exception.DataNotFoundException if record does not exist
     */
    MemoryRecordDTO update(Long id, String content);

    /**
     * Delete a memory record by its ID.
     *
     * @param id The unique identifier of the memory record
     * @return Number of records deleted (0 or 1)
     */
    int deleteById(Long id);

    /**
     * List memory records with pagination.
     *
     * @param pageNum Page number (1-indexed)
     * @param pageSize Number of records per page
     * @return Paginated response with memory records
     */
    PageResponse<MemoryRecordDTO> list(Integer pageNum, Integer pageSize);
}
