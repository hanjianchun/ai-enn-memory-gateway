---

description: "Task list for Spring AI ChatModel Q&A & RAG feature implementation"
---

# Tasks: Spring AI ChatModel Q&A & RAG

**Input**: Design documents from `/specs/002-spring-ai-chatmodel/`
**Prerequisites**: plan.md, spec.md

**Tests**: Not requested in feature specification

**Organization**: Tasks are grouped by user story to enable independent implementation and testing of each story.

## Part 1: Original ChatModel Q&A (COMPLETED)
*ChatModel basic Q&A functionality has been implemented previously.*

- [X] T001-T064: All Spring AI ChatModel Q&A tasks completed
- [X] Phase 1-3: Dependencies, DTOs, ChatAPI controller functional

## Part 2: RAG Feature Extension (NEW TASKS)
*RAG extension adds document-based Q&A capabilities.*

---

## Phase 7: Setup for RAG (Additional Dependencies) - COMPLETED ✓

**Purpose**: Add RAG-specific dependencies (VectorStore, Apache Tika, EmbeddingModel)

- [X] T065 Read parent pom.xml dependencyManagement section to prepare for new BOM entries
- [X] T066 Add Apache Tika version to parent pom.xml dependencyManagement
- [X] T067 [P] Read ai-enn-memory-gateway-integration/pom.xml existing dependencies
- [X] T068 Add spring-ai-pgvector-store-spring-boot-starter dependency to ai-enn-memory-gateway-integration/pom.xml
- [X] T069 spring-ai-openai-spring-boot-starter already includes embeddings
- [X] T070 Add tika-core dependency to ai-enn-memory-gateway-integration/pom.xml
- [X] T071 Add tika-parsers-standard-package dependency to ai-enn-memory-gateway-integration/pom.xml
- [X] T072 Compile integration module to verify new dependencies resolve correctly

**Checkpoint**: Phase 7 Complete - RAG dependencies successfully added and verified

---

## Phase 8: Foundational RAG DTOs - COMPLETED ✓

**Purpose**: Create shared DTOs for document management and RAG chat that all RAG user stories depend on

- [X] T073 Create DocumentStatus enum (PENDING, PROCESSING, COMPLETED, FAILED) in ai-enn-memory-gateway-facade/src/main/java/com/enn/memory/facade/ai/enums/DocumentStatus.java
- [X] T074 [P] Create UploadDocumentRequest.java with fields (file, fileName) in ai-enn-memory-gateway-facade/src/main/java/com/enn/memory/facade/ai/dto/UploadDocumentRequest.java
- [X] T075 Add validation annotations (@NotBlank, @NotNull) to UploadDocumentRequest.java
- [X] T076 Create DocumentResponse.java with id, fileName, fileType, fileSize, chunkCount, status, createdAt in ai-enn-memory-gateway-facade/src/main/java/com/enn/memory/facade/ai/dto/DocumentResponse.java
- [X] T077 [P] Create DocumentListResponse.java with documents List and total count in ai-enn-memory-gateway-facade/src/main/java/com/enn/memory/facade/ai/dto/DocumentListResponse.java
- [X] T078 Add Lombok annotations to all new DTOs
- [X] T079 [P] Create RAGChatRequest.java with question, topK, optional model/temperature/maxTokens in ai-enn-memory-gateway-facade/src/main/java/com/enn/memory/facade/ai/dto/RAGChatRequest.java
- [X] T080 Add validation annotations (@NotBlank, @Min, @Max) to RAGChatRequest.java
- [X] T081 Create DocumentSource.java with documentId, documentName, chunkId, chunkContent, similarity in ai-enn-memory-gateway-facade/src/main/java/com/enn/memory/facade/ai/dto/DocumentSource.java
- [X] T082 [P] Create RAGChatResponse.java with answer, sources list, model, latency, retrievalLatency in ai-enn-memory-gateway-facade/src/main/java/com/enn/memory/facade/ai/dto/RAGChatResponse.java
- [X] T083 Add Lombok annotations (@Data, @Builder, etc.) to RAG DTOs
- [X] T084 Compile facade module to verify all RAG DTOs build correctly

**Checkpoint**: RAG DTO foundation ready - document and RAG chat implementation can now begin

---

## Phase 9: User Story 4 - Document Upload & Management (Priority: P1) 🎯 RAG MVP - COMPLETED ✓

**Goal**: Support uploading local documents (PDF, TXT, MD, DOCX) and provide document management APIs

**Independent Test**: Upload a document via POST /v1/documents/upload, verify document metadata is stored, and document file is saved to disk

### Implementation for User Story 4

#### Data Layer (DAL)

- [X] T085 Create DocumentPO.java with id, fileName, filePath, fileType, fileSize, chunkCount, status, createdAt, updatedAt in ai-enn-memory-gateway-dal/src/main/java/com/enn/memory/dal/po/DocumentPO.java
- [X] T086 Add Lombok annotations to DocumentPO.java
- [X] T087 [P] Create DocumentMapper.java interface with CRUD methods in ai-enn-memory-gateway-dal/src/main/java/com/enn/memory/dal/mapper/DocumentMapper.java
- [X] T088 DocumentMapper.xml intentionally deleted - MyBatis-Plus BaseMapper provides CRUD automatically
- [X] T089 Compile DAL module to verify Document mapper builds correctly

#### Integration Layer (File Storage)

- [X] T090 Create package com.enn.memory.integration.ai.service (exists)
- [X] T091 Create DocumentStorageService.java for file system operations in ai-enn-memory-gateway-integration/src/main/java/com/enn/memory/integration/ai/service/DocumentStorageService.java
- [X] T092 Implement saveFile method in DocumentStorageService.java to store multipart file to disk
- [X] T093 [P] Implement deleteFile method in DocumentStorageService.java to remove file from disk
- [X] T094 Implement getFileType detection method in DocumentStorageService.java based on file extension
- [X] T095 Add file size validation logic (10MB limit) in DocumentStorageService.java

#### Service Layer (Document Management)

- [X] T096 Create package com.enn.memory.core.service.ai (exists)
- [X] T097 Create DocumentCoreService.java in ai-enn-memory-gateway-service/ai-enn-memory-gateway-core-service/src/main/java/com/enn/memory/core/service/ai/DocumentCoreService.java
- [X] T098 Inject DocumentMapper and DocumentStorageService in DocumentCoreService.java
- [X] T099 Implement uploadDocument method in DocumentCoreService.java that saves file, stores metadata, returns DocumentResponse
- [X] T100 [P] Implement listDocuments method in DocumentCoreService.java with pagination and status filter
- [X] T101 Implement deleteDocument method in DocumentCoreService.java that removes file and metadata
- [X] T102 Add file type validation in DocumentCoreService.java (support PDF, TXT, MD, DOCX only)

#### Web Layer (Document API)

- [X] T103 Add core-service and facade module dependencies to ai-enn-memory-gateway-web/pom.xml (already present)
- [X] T104 Create DocumentController.java in ai-enn-memory-gateway-web/src/main/java/com/enn/memory/web/controller/DocumentController.java
- [X] T105 Define POST /v1/documents/upload endpoint with MultipartFile parameter in DocumentController.java
- [X] T106 [P] Define GET /v1/documents endpoint with page, size, status query parameters in DocumentController.java
- [X] T107 Define DELETE /v1/documents/{id} endpoint in DocumentController.java
- [X] T108 Inject DocumentCoreService in DocumentController.java
- [X] T109 Implement uploadDocument handler in DocumentController.java with validation
- [X] T110 [P] Implement listDocuments handler in DocumentController.java
- [X] T111 Implement deleteDocument handler in DocumentController.java
- [X] T112 Add @ExceptionHandler for file size exceeded error (413) in DocumentController.java
- [X] T113 Add @ExceptionHandler for unsupported file type error (400) in DocumentController.java
- [X] T114 Add @ExceptionHandler for document not found error (404) in DocumentController.java

#### Testing

- [ ] T115 Test POST /v1/documents/upload with valid PDF file (manual testing)
- [ ] T116 [P] Test POST /v1/documents/upload with unsupported file type to verify 400 error (manual testing)
- [ ] T117 [P] Test POST /v1/documents/upload with file exceeding 10MB to verify 413 error (manual testing)
- [ ] T118 Test GET /v1/documents to list uploaded documents (manual testing)
- [ ] T119 [P] Test GET /v1/documents with status filter (manual testing)
- [ ] T120 Test DELETE /v1/documents/{id} to remove document and verify file deletion (manual testing)

**Checkpoint**: User Story 4 complete - document upload and management functional

---

## Phase 10: User Story 5 - Document Vectorization & Indexing (Priority: P1) - COMPLETED ✓

**Goal**: Automatic document chunking, vectorization, and storage to PostgreSQL pgvector

**Why This Story**: RAG cannot work without vectorized documents - this enables semantic search

**Independent Test**: After uploading a document, verify it is automatically chunked, vectors generated, and stored in pgvector

### Prerequisites
User Story 4 must be complete (upload provides documents to vectorize)

### Implementation for User Story 5

#### Database Setup

- [X] T121 Create pgvector extension SQL script in ai-enn-memory-gateway-starter/src/main/resources/db/create_pgvector_extension.sql
- [ ] T122 [P] Verify PostgreSQL has pgvector extension installed (manual check or automated test)

#### Configuration

- [X] T123 Read ai-enn-memory-gateway-starter/src/main/resources/application.properties
- [X] T124 Add Spring AI VectorStore pgvector configuration properties to ai-enn-memory-gateway-starter/src/main/resources/application.properties
- [X] T125 [P] Add document storage location configuration to ai-enn-memory-gateway-starter/src/main/resources/application.properties
- [X] T126 Add chunk size and overlap configuration to ai-enn-memory-gateway-starter/src/main/resources/application.properties
- [X] T127 Add async thread pool configuration to ai-enn-memory-gateway-starter/src/main/resources/application.properties

#### Integration Layer (Vectorization)

- [X] T128 Create VectorStoreConfig.java configuration class in ai-enn-memory-gateway-integration/src/main/java/com/enn/memory/integration/ai/config/VectorStoreConfig.java
- [X] T129 Configure PgVectorStore bean with PostgreSQL DataSource in VectorStoreConfig.java (auto-configured)
- [X] T130 Configure EmbeddingModel bean (OpenAI) in VectorStoreConfig.java (auto-configured)
- [X] T131 [P] Create DocumentChunk.java entity in ai-enn-memory-gateway-integration/src/main/java/com/enn/memory/integration/ai/entity/DocumentChunk.java
- [X] T132 Add Lombok annotations to DocumentChunk.java
- [X] T133 Create DocumentParseService.java using Apache Tika in ai-enn-memory-gateway-integration/src/main/java/com/enn/memory/integration/ai/service/DocumentParseService.java
- [X] T134 Implement extractText method in DocumentParseService.java to read file and extract text content
- [X] T135 [P] Create DocumentVectorService.java in ai-enn-memory-gateway-integration/src/main/java/com/enn/memory/integration/ai/service/DocumentVectorService.java
- [X] T136 Implement chunkText method in DocumentVectorService.java using Spring AI TokenChunker
- [X] T137 Implement vectorizeChunks method in DocumentVectorService.java that calls EmbeddingModel on each chunk
- [X] T138 [P] Create VectorStoreService.java in ai-enn-memory-gateway-integration/src/main/java/com/enn/memory/integration/ai/service/VectorStoreService.java
- [X] T139 Implement storeVectors method in VectorStoreService.java that saves chunks to PgVectorStore
- [X] T140 Implement searchVectors method in VectorStoreService.java for semantic search

#### Service Layer (Async Vectorization)

- [X] T141 Update DocumentCoreService.java to trigger async vectorization after upload
- [X] T142 Create @Async vectorizeDocument method in DocumentCoreService.java with ThreadPoolTaskExecutor
- [X] T143 [P] Inject DocumentParseService, DocumentVectorService, VectorStoreService in DocumentCoreService.java
- [X] T144 Implement document status update logic (PENDING → PROCESSING → COMPLETED)
- [X] T145 Implement error handling for vectorization failures (set status to FAILED)
- [X] T146 Update DocumentMapper.xml to include status update queries (Not needed - MyBatis-Plus UpdateWrapper)
- [X] T147 [P] Add logging for vectorization progress in DocumentCoreService.java
- [ ] T148 Test async vectorization by uploading a document and checking pgvector

#### Integration Tests

- [ ] T149 Test document parsing with PDF file
- [ ] T150 [P] Test document parsing with TXT file
- [ ] T151 Test document chunking logic produces reasonable chunks
- [ ] T152 Test vector generation produces non-zero vectors
- [ ] T153 Test vector storage successfully saves to PgVectorStore
- [ ] T154 [P] Test semantic search retrieves relevant chunks

**Checkpoint**: User Story 5 complete - documents are automatically vectorized and stored

---

## Phase 11: User Story 6 - RAG Chat API (Priority: P1) - COMPLETED ✓

**Goal**: RAG question-answering API that retrieves relevant document chunks and generates context-aware answers

**Independent Test**: Upload a document, ask a question about its content via /v1/rag/chat, verify response is based on document and includes sources

### Prerequisites
User Story 5 must be complete (requires vectorized documents for retrieval)

### Implementation for User Story 6

#### Service Layer (RAG Chat Logic)

- [X] T155 Create RAGChatCoreService.java in ai-enn-memory-gateway-service/ai-enn-memory-gateway-core-service/src/main/java/com/enn/memory/core/service/ai/RAGChatCoreService.java
- [X] T156 Inject ChatAIService (from ChatModel), VectorStoreService, DocumentMapper in RAGChatCoreService.java
- [X] T157 Implement ragChat method in RAGChatCoreService.java accepting RAGChatRequest
- [X] T158 Implement question vectorization logic in RAGChatCoreService.java using EmbeddingModel
- [X] T159 [P] Implement top-k vector search logic in RAGChatCoreService.java using VectorStoreService
- [X] T160 Implement context building from retrieved chunks in RAGChatCoreService.java
- [X] T161 Implement prompt construction with retrieved context in RAGChatCoreService.java
- [X] T162 Call ChatModel with augmented prompt in RAGChatCoreService.java
- [X] T163 [P] Build RAGChatResponse with answer and sources in RAGChatCoreService.java
- [X] T164 Add latency measurement for retrieval in RAGChatCoreService.java
- [X] T165 Implement check for empty vector store (no documents uploaded) and return appropriate message
- [X] T166 Implement handling when no relevant chunks found (low similarity threshold)

#### Web Layer (RAG Chat API)

- [X] T167 Create RAGChatController.java in ai-enn-memory-gateway-web/src/main/java/com/enn/memory/web/controller/RAGChatController.java
- [X] T168 Define POST /v1/rag/chat endpoint in RAGChatController.java
- [X] T169 Inject RAGChatCoreService in RAGChatController.java
- [X] T170 [P] Implement endpoint handler in RAGChatController.java with request validation
- [X] T171 Add @Valid annotation to RAGChatRequest parameter in RAGChatController.java
- [X] T172 Add @ExceptionHandler for empty vector store in RAGChatController.java
- [X] T173 Add @ExceptionHandler for no relevant documents found in RAGChatController.java
- [X] T174 Add latency logging in RAGChatController.java

#### Testing

- [ ] T175 Test POST /v1/rag/chat with question about uploaded document content
- [ ] T176 Verify response contains answer based on document (not hallucination)
- [ ] T177 [P] Verify response includes sources (documentId, documentName, chunkId, similarity)
- [ ] T178 Test POST /v1/rag/chat when no documents are uploaded
- [ ] T179 [P] Test POST /v1/rag/chat with topK parameter variations
- [ ] T180 Test POST /v1/rag/chat with optional model parameter overrides
- [ ] T181 Test retrieval latency meets < 1 second requirement
- [ ] T182 [P] Test end-to-end RAG flow with multiple documents
- [ ] T183 Test question unrelated to documents returns appropriate message

**Checkpoint**: User Story 6 complete - full RAG Q&A system functional

---

## Phase 12: Polish & Cross-Cutting Concerns for RAG

**Purpose**: Code quality improvements, logging, monitoring for RAG features

- [X] T184 [P] Add JavaDoc comments to all Document POs, DTOs, and services
- [X] T185 Add logging statements for document upload operations
- [X] T186 Add logging statements for vectorization progress
- [X] T187 [P] Add logging statements for RAG chat operations (question, retrieval count, answer)
- [X] T188 Review all RAG code for Lombok usage consistency
- [X] T189 [P] Verify all imports are organized and unused imports removed in RAG controllers
- [X] T190 Verify all imports are organized and unused imports removed in RAG services
- [X] T191 Add exception handlers for vector store errors
- [X] T192 [P] Add exception handlers for embedding model errors
- [ ] T193 Add metrics for document count, chunk count, vectorization latency
- [ ] T194 Add configuration validation (pgvector extension, storage directory writable)

---

## Dependencies & Execution Order

### Phase Dependencies (RAG Extension)

- **Phase 7 (RAG Setup)**: No dependencies - adds RAG-specific dependencies
- **Phase 8 (RAG DTOs)**: Depends on Phase 7 - BLOCKS all RAG user stories
- **Phase 9 (US4)**: Depends on Phase 8 - Document Management (can start after DTOs)
- **Phase 10 (US5)**: Depends on Phase 9 - Vectorization (needs documents from US4)
- **Phase 11 (US6)**: Depends on Phase 10 - RAG Chat (needs vectors from US5)
- **Phase 12 (Polish)**: Depends on Phase 9, 10, 11 - Polish after all RAG features

### User Story Dependencies (RAG)

| User Story | Priority | Dependencies | Can Start After |
|------------|----------|--------------|-----------------|
| User Story 4 | P1 | None (except Phase 8 DTOs) | Phase 8 (RAG DTOs) |
| User Story 5 | P1 | User Story 4 (needs documents) | Phase 9 (US4) |
| User Story 6 | P1 | User Story 5 (needs vectors) | Phase 10 (US5) |

### Dependency Graph (RAG Extension)

```
Phase 7 (RAG Setup)
    ↓
Phase 8 (RAG DTOs)
    ↓
Phase 9 (US4 - Document Management)
    ↓
Phase 10 (US5 - Vectorization)
    ↓
Phase 11 (US6 - RAG Chat)
    ↓
Phase 12 (RAG Polish)
```

### Overall Feature Dependencies (ChatModel + RAG)

```
[T001-T064] ChatModel Q&A (Completed) →
    ↓
[Phase 7-8] RAG Setup & DTOs →
    ↓
[Phase 9] US4: Document Management →
    ↓
[Phase 10] US5: Vectorization →
    ↓
[Phase 11] US6: RAG Chat →
    ↓
[Phase 12] RAG Polish
```

### Parallel Opportunities (RAG)

- **Phase 7**: T067 can run in parallel with T066
- **Phase 8**: T077, T079, T081, T082 can all run in parallel (different DTOs)
- **Phase 9 (US4)**: Multiple tasks marked [P] can run parallel
- **Phase 10 (US5)**: Several [P] tasks can run parallel during vectorization implementation
- **Phase 11 (US6)**: T159, T163 can run in parallel with some tasks
- **Phase 12**: All [P] tasks can run in parallel

---

## Parallel Example: User Story 5 (Vectorization)

```bash
# Launch independent tasks in parallel (different files):
Task: "Create DocumentChunk.java entity"
Task: "Implement extractText method in DocumentParseService.java"
Task: "Create VectorStoreService.java"
Task: "Add logging for vectorization progress in DocumentCoreService.java"

# Launch tests in parallel after implementation:
Task: "Test document parsing with PDF file"
Task: "Test document parsing with TXT file"
Task: "Test vector generation produces non-zero vectors"
```

---

## Implementation Strategy

### MVP For RAG (US4 + US5 + US6)

1. **Complete Phase 7-8**: RAG Setup and DTOs
2. **Complete Phase 9**: User Story 4 - Document Management
   - **STOP and VALIDATE**: Uploads documents, stores metadata, saves files to disk
3. **Complete Phase 10**: User Story 5 - Vectorization
   - **STOP and VALIDATE**: Documents auto-chunked and vectorized
4. **Complete Phase 11**: User Story 6 - RAG Chat
   - **STOP and VALIDATE**: RAG Q&A returns document-based answers with sources
5. **Complete Phase 12**: Polish and cross-cutting concerns

### Incremental Delivery (RAG)

1. **RAG Setup + DTOs** → Dependencies configured, RAG DTOs ready
2. **Add User Story 4** → Document uploads work → Demo: Users can upload documents
3. **Add User Story 5** → Vectorization works → Demo: Documents automatically indexed
4. **Add User Story 6** → RAG Chat works → Demo: Users can ask questions and get sourced answers
5. Each phase adds value without breaking previous work

### Dependency-Aware Strategy (RAG)

This RAG extension has strict story dependencies:
- User Story 4 creates the document management foundation
- User Story 5 vectorizes documents from Story 4
- User Story 6 queries vectors from Story 5

Recommended sequence:
1. Complete Phase 7-8 (RAG Setup + DTOs)
2. Complete Phase 9 (User Story 4) - Document Management
3. Complete Phase 10 (User Story 5) - Vectorization (depends on US4)
4. Complete Phase 11 (User Story 6) - RAG Chat (depends on US5)
5. Complete Phase 12 (Polish)

---

## MVP Suggestion

### Minimum Viable Product for RAG Extension

To demonstrate RAG functionality with minimal implementation:

**Essential Tasks**:
1. Phase 7-8: Setup and DTOs (T065-T084)
2. Phase 9 (US4) - Core Tasks:
   - T085-T089: Document PO and Mapper
   - T091-T095: DocumentStorageService (min upload)
   - T097-T099: DocumentCoreService upload method
   - T104-T105, T108-T109: DocumentController upload endpoint
   - T115-T117: Basic upload tests

3. Phase 10 (US5) - Core Tasks:
   - T121-T126: Database and Configuration
   - T128-T130: VectorStore and EmbeddingModel setup
   - T133-T134: DocumentParseService (min text extraction)
   - T136-T137: Basic chunking and vectorization
   - T138-T139: VectorStoreService (min storage)
   - T141-T146: Async vectorization in DocumentCoreService
   - T148: Test vectorization

4. Phase 11 (US6) - Core Tasks:
   - T155-T164: RAGChatCoreService (basic RAG flow)
   - T167-T170: RAGChatController
   - T175-T177: RAG chat test

**Total MVP Tasks**: ~40 tasks out of 130 total RAG tasks

**What MVP Demonstrates**:
1. Document upload works
2. Documents are automatically parsed, chunked, and vectorized
3. Users can ask questions and get answers based on uploaded documents
4. Answers include source attribution

---

## Notes

- [P] tasks = different files, no dependencies within the same phase
- [Story] label maps task to specific user story (US4, US5, US6 for RAG)
- Each user story should be independently testable
- RAG follows same constitution rules: Spring AI only in integration module, DTOs in facade
- Strict dependency chain: US4 → US5 → US6 (must complete in order)
- Async vectorization ensures upload API remains responsive
- VectorStore uses existing PostgreSQL with pgvector extension (no new database)
- Commit after each task or logical group
- Stop at any checkpoint to validate story independently
