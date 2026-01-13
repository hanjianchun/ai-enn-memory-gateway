package com.enn.memory.facade.ai.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

/**
 * Request DTO for uploading a document for RAG processing.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UploadDocumentRequest {

    /**
     * The file to upload.
     */
    @NotBlank(message = "File is required")
    private MultipartFile file;

    /**
     * Optional custom file name. If not provided, uses the original file name.
     */
    private String fileName;

    /**
     * Get the file name to use, prefer custom name if provided.
     */
    public String getFileNameToUse() {
        return fileName != null && !fileName.trim().isEmpty() ? fileName.trim() : file.getOriginalFilename();
    }
}
