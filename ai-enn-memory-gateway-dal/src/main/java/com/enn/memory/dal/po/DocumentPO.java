package com.enn.memory.dal.po;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Document PO (Persistent Object) for storing document metadata in PostgreSQL.
 * MyBatis-Plus entity with annotations for automatic CRUD operations.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("test_document")  // MyBatis-Plus table mapping
public class DocumentPO {

    /**
     * Primary key - Document ID (auto-increment).
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * Original file name.
     */
    @TableField("file_name")
    private String fileName;

    /**
     * Absolute file path where document is stored.
     */
    @TableField("file_path")
    private String filePath;

    /**
     * File type/extension (PDF, TXT, MD, DOCX, etc.).
     */
    @TableField("file_type")
    private String fileType;

    /**
     * File size in bytes.
     */
    @TableField("file_size")
    private Long fileSize;

    /**
     * Number of chunks created during vectorization.
     */
    @TableField("chunk_count")
    private Integer chunkCount;

    /**
     * Processing status (PENDING, PROCESSING, COMPLETED, FAILED).
     * Stored as string in database, converted to DocumentStatus enum in service layer.
     */
    @TableField("status")
    private String status;

    /**
     * Document creation timestamp (auto-filled on insert).
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * Last update timestamp (auto-filled on insert and update).
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
