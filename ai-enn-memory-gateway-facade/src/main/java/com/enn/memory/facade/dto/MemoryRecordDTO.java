package com.enn.memory.facade.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Memory Record Data Transfer Object
 *
 * <p>This DTO represents a memory record entity in the system.
 * It is used for data transfer between layers (facade, service, integration).
 *
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemoryRecordDTO {

    /**
     * Primary key ID
     */
    private Long id;

    /**
     * Content of the memory record
     */
    private String content;

    /**
     * Creation timestamp
     */
    private LocalDateTime createTime;

    /**
     * Last update timestamp
     */
    private LocalDateTime updateTime;
}
