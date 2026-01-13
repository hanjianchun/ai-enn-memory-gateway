package com.enn.memory.integration.ai.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Set;

/**
 * Service for managing document file storage.
 * Handles saving, deleting, and detecting file types.
 */
@Slf4j
@Service
public class DocumentStorageService {

    /**
     * Base storage location for documents.
     */
    @Value("${memory.document.storage.location:${user.home}/.ai-enn-memory/documents}")
    private String baseStorageLocation;

    /**
     * Maximum file size in bytes (default: 10MB).
     */
    @Value("${memory.document.max-size-mb:10}")
    private int maxSizeMB;

    /**
     * Supported file types.
     */
    private static final Set<String> SUPPORTED_FILE_TYPES = Set.of("pdf", "txt", "md", "docx");

    /**
     * Saves a multipart file to disk.
     *
     * @param file        the multipart file to save
     * @param fileName    the original file name
     * @return the absolute path where file was saved
     * @throws IOException if file operation fails
     * @throws IllegalArgumentException if file size exceeds limit or type not supported
     */
    public String saveFile(MultipartFile file, String fileName) throws IOException {
        // Validate file size
        if (file.getSize() > maxSizeMB * 1024L * 1024L) {
            throw new IllegalArgumentException(
                String.format("File size %d bytes exceeds maximum allowed size %d MB",
                    file.getSize(), maxSizeMB)
            );
        }

        // Validate file type
        String fileExtension = getFileType(fileName);
        if (!SUPPORTED_FILE_TYPES.contains(fileExtension.toLowerCase())) {
            throw new IllegalArgumentException(
                String.format("Unsupported file type: %s. Supported types: %s",
                    fileExtension, SUPPORTED_FILE_TYPES)
            );
        }

        // Generate storage path: base/DATE/generateUniqueID.ext
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String uniqueFileName = generateUniqueId() + "." + fileExtension;
        Path storagePath = Paths.get(baseStorageLocation, datePath, uniqueFileName);

        // Create directories if they don't exist
        Files.createDirectories(storagePath.getParent());

        // Copy file to storage location
        Files.copy(file.getInputStream(), storagePath, StandardCopyOption.REPLACE_EXISTING);

        log.info("Saved file: {} to: {} (size: {} bytes)", fileName, storagePath, file.getSize());

        return storagePath.toAbsolutePath().toString();
    }

    /**
     * Deletes a file from disk.
     *
     * @param filePath the absolute file path to delete
     * @throws IOException if deletion fails
     */
    public void deleteFile(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        if (Files.exists(path)) {
            Files.delete(path);
            log.info("Deleted file: {}", filePath);
        } else {
            log.warn("File not found for deletion: {}", filePath);
        }
    }

    /**
     * Detects file type from file name (extension).
     *
     * @param fileName the file name
     * @return the file extension (lowercase, without dot)
     */
    public String getFileType(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            throw new IllegalArgumentException("File name cannot be empty");
        }

        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex == -1 || lastDotIndex == fileName.length() - 1) {
            throw new IllegalArgumentException("File must have an extension");
        }

        return fileName.substring(lastDotIndex + 1).toLowerCase();
    }

    /**
     * Validates if file is within size limit.
     *
     * @param fileSize the file size in bytes
     * @return true if file size is valid
     */
    public boolean isFileSizeValid(long fileSize) {
        return fileSize <= maxSizeMB * 1024L * 1024L;
    }

    /**
     * Validates if file type is supported.
     *
     * @param fileName the file name
     * @return true if file type is supported
     */
    public boolean isFileTypeSupported(String fileName) {
        String fileType = getFileType(fileName);
        return SUPPORTED_FILE_TYPES.contains(fileType);
    }

    /**
     * Gets the maximum allowed file size in bytes.
     *
     * @return max file size in bytes
     */
    public long getMaxFileSizeBytes() {
        return (long) maxSizeMB * 1024L * 1024L;
    }

    /**
     * Generates a unique ID for file naming.
     * Uses current timestamp + random number.
     *
     * @return unique ID string
     */
    private String generateUniqueId() {
        return System.currentTimeMillis() + "-" + (int) (Math.random() * 10000);
    }
}
