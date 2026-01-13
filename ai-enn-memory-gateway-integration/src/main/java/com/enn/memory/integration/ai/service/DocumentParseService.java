package com.enn.memory.integration.ai.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;

/**
 * Document Parse Service
 *
 * This service uses Apache Tika to extract text content from various document formats
 * including PDF, TXT, MD, and DOCX files.
 */
@Slf4j
@Service
public class DocumentParseService {

    private final Tika tika;

    public DocumentParseService() {
        this.tika = new Tika();
    }

    /**
     * Extract text content from a file
     *
     * @param file The file to extract text from
     * @return The extracted text content
     * @throws IOException if file cannot be read
     * @throws TikaException if Tika cannot parse the file
     */
    public String extractText(File file) throws IOException, TikaException {
        log.info("Extracting text from file: {}", file.getName());

        String text = tika.parseToString(file);

        log.info("Successfully extracted {} characters from file: {}", text.length(), file.getName());
        return text;
    }

    /**
     * Determine if a file type is supported for parsing
     *
     * @param fileName The name of the file
     * @return true if the file type is supported, false otherwise
     */
    public boolean isFileTypeSupported(String fileName) {
        String lowerFileName = fileName.toLowerCase();
        return lowerFileName.endsWith(".pdf")
                || lowerFileName.endsWith(".txt")
                || lowerFileName.endsWith(".md")
                || lowerFileName.endsWith(".docx");
    }
}
