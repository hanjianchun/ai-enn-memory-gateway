package com.enn.memory.core.service.ai;

import com.enn.memory.dal.mapper.DocumentMapper;
import com.enn.memory.dal.po.DocumentPO;
import com.enn.memory.facade.ai.dto.DocumentSource;
import com.enn.memory.facade.ai.dto.RAGChatRequest;
import com.enn.memory.facade.ai.dto.RAGChatResponse;
import com.enn.memory.integration.ai.entity.DocumentChunk;
import com.enn.memory.integration.ai.service.ChatAIService;
import com.enn.memory.integration.ai.service.VectorStoreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * RAG Chat Core Service - Core business logic for RAG question-answering
 *
 * This service handles the RAG (Retrieval-Augmented Generation) chat flow:
 * 1. Vectorize the user's question
 * 2. Search for relevant document chunks
 * 3. Build context from retrieved chunks
 * 4. Generate answer using ChatModel with retrieved context
 * 5. Return response with sources
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RAGChatCoreService {

    private final ChatAIService chatAIService;
    private final VectorStoreService vectorStoreService;
    private final DocumentMapper documentMapper;
    private final ChatModel chatModel;

    /**
     * Process RAG chat request
     *
     * @param request RAGChatRequest containing question and options
     * @return RAGChatResponse containing answer and sources
     */
    public RAGChatResponse ragChat(RAGChatRequest request) {
        long startTime = System.currentTimeMillis();

        log.info("Processing RAG chat request - question: {}, topK: {}", request.getQuestion(), request.getTopK());

        // Check if vector store has any documents
        if (!vectorStoreService.hasDocuments()) {
            log.warn("Vector store is empty - no documents available for RAG");
            String noDocsAnswer = "I don't have any documents to reference. Please upload documents first.";

            return RAGChatResponse.builder()
                    .answer(noDocsAnswer)
                    .sources(new ArrayList<>())
                    .model("gpt-4")
                    .latency(System.currentTimeMillis() - startTime)
                    .retrievalLatency(0L)
                    .build();
        }

        // Retrieve relevant chunks from vector store
        long retrievalStart = System.currentTimeMillis();
        List<DocumentChunk> relevantChunks = vectorStoreService.searchVectors(
                request.getQuestion(),
                request.getTopK()
        );
        long retrievalEnd = System.currentTimeMillis();
        long retrievalLatencyMs = retrievalEnd - retrievalStart;

        log.info("Retrieved {} relevant chunks in {}ms", relevantChunks.size(), retrievalLatencyMs);

        // Check if we found any relevant chunks
        if (relevantChunks.isEmpty()) {
            log.warn("No relevant chunks found for question");
            String noMatchAnswer = "I couldn't find relevant information in the documents to answer your question.";

            return RAGChatResponse.builder()
                    .answer(noMatchAnswer)
                    .sources(new ArrayList<>())
                    .model("gpt-4")
                    .latency(System.currentTimeMillis() - startTime)
                    .retrievalLatency(retrievalLatencyMs)
                    .build();
        }

        // Build context from retrieved chunks
        String context = buildContext(relevantChunks);
        log.debug("Built context with {} characters", context.length());

        // Build prompt with context
        String prompt = buildPrompt(request.getQuestion(), context);

        // Generate answer using ChatModel with retrieved context
        log.info("Generating answer with context...");
        ChatResponse chatResponse = chatModel.call(new Prompt(prompt));
        String answer = chatResponse.getResult().getOutput().getText();

        // Build sources from retrieved chunks
        List<DocumentSource> sources = buildSources(relevantChunks);

        long endTime = System.currentTimeMillis();
        long latencyMs = endTime - startTime;

        log.info("RAG chat completed - latency: {}ms, retrievalLatency: {}ms, sources: {}",
                latencyMs, retrievalLatencyMs, sources.size());

        return RAGChatResponse.builder()
                .answer(answer)
                .sources(sources)
                .model("gpt-4")
                .latency(latencyMs)
                .retrievalLatency(retrievalLatencyMs)
                .build();
    }

    /**
     * Build context string from retrieved document chunks
     *
     * @param chunks List of retrieved document chunks
     * @return Context string for the prompt
     */
    private String buildContext(List<DocumentChunk> chunks) {
        StringBuilder context = new StringBuilder();
        for (int i = 0; i < chunks.size(); i++) {
            DocumentChunk chunk = chunks.get(i);
            Map<String, Object> metadata = chunk.getMetadata();

            String documentName = metadata != null && metadata.containsKey("documentName") ?
                    metadata.get("documentName").toString() : "Unknown Document";

            context.append(String.format("[Document %d: %s]\n%s\n\n", i + 1, documentName, chunk.getContent()));
        }
        return context.toString();
    }

    /**
     * Build prompt with question and context
     *
     * @param question The user's question
     * @param context The retrieved document context
     * @return The complete prompt for the ChatModel
     */
    private String buildPrompt(String question, String context) {
        return String.format("""
            You are a helpful assistant that answers questions based on the provided document context.

            Context:
            %s

            Question: %s

            Instructions:
            - Answer the question using ONLY the provided context
            - If the context doesn't contain the answer, say "I couldn't find relevant information in the documents"
            - Be concise and accurate
            - Include citations in your answer using [Document X] format where X is the document number

            Answer:
            """, context, question);
    }

    /**
     * Build source list from retrieved chunks for response
     *
     * @param chunks List of retrieved document chunks
     * @return List of DocumentSource objects
     */
    private List<DocumentSource> buildSources(List<DocumentChunk> chunks) {
        Map<Long, DocumentPO> documentMap = new HashMap<>();

        // Fetch document names for all unique document IDs
        Set<Long> documentIds = chunks.stream()
                .map(DocumentChunk::getDocumentId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        for (Long docId : documentIds) {
            DocumentPO doc = documentMapper.selectById(docId);
            if (doc != null) {
                documentMap.put(docId, doc);
            }
        }

        // Build source list
        return chunks.stream()
                .map(chunk -> {
                    DocumentPO doc = documentMap.get(chunk.getDocumentId());
                    String documentName = doc != null ? doc.getFileName() : "Unknown";

                    return DocumentSource.builder()
                            .documentId(chunk.getDocumentId())
                            .documentName(documentName)
                            .chunkId(chunk.getId())
                            .chunkContent(truncateContent(chunk.getContent(), 200))
                            .similarity(null) // Spring AI 1.0.0-M5 doesn't expose similarity in results
                            .build();
                })
                .collect(Collectors.toList());
    }

    /**
     * Truncate content to a maximum length for display
     *
     * @param content The content to truncate
     * @param maxLength Maximum length
     * @return Truncated content with ellipsis if needed
     */
    private String truncateContent(String content, int maxLength) {
        if (content == null || content.length() <= maxLength) {
            return content;
        }
        return content.substring(0, maxLength) + "...";
    }
}
