# Implementation Plan: Spring AI ChatModel Q&A & RAG

**Branch**: `002-spring-ai-chatmodel` | **Date**: 2026-01-13 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/002-spring-ai-chatmodel/spec.md`

This plan extends the existing Spring AI ChatModel Q&A feature with RAG (Retrieval-Augmented Generation) capabilities, building a local document-based Q&A system.

## Summary

This feature extends the existing Spring AI ChatModel implementation with RAG capabilities to enable document-based Q&A. The implementation will:

1. Add document management APIs (upload, delete, list) supporting PDF, TXT, MD, DOCX formats
2. Implement document chunking and vectorization using Apache Tika and Spring AI EmbeddingModel
3. Store vectors in PostgreSQL with pgvector extension (reusing existing database infrastructure)
4. Provide RAG chat API that retrieves relevant document chunks and generates context-aware answers
5. Support async document vectorization to avoid blocking user workflows

**Technical Approach**:
- Use Spring AI VectorStore API for vector database operations
- Leverage Apache Tika for multi-format document parsing
- Implement TokenChunker for intelligent document splitting
- Use Spring AI EmbeddingModel for text-to-vector conversion
- Integrate with existing ChatModel for answer generation with retrieved context
- Follow project's layered architecture: Web → Service → Integration → Facade/Common/DAL

## Technical Context

**Language/Version**: Java 17 (per constitution)
**Primary Dependencies**:
- Spring AI 1.0.0-M5+ (ChatModel, EmbeddingModel, VectorStore)
- Apache Tika for document parsing
- PostgreSQL pgvector extension (reusing existing database)
- Spring Boot 3.2.5
- MyBatis-Plus 3.5.5 (for Document entity - per constitution)

**Storage**:
- Local file system for document storage
- PostgreSQL for document metadata (Document PO using MyBatis-Plus)
- PostgreSQL pgvector for vector storage

**Testing**: JUnit 5, Spring Boot Test
**Target Platform**: Linux server
**Project Type**: web (backend application)
**Performance Goals**:
- Vector retrieval < 1 second
- RAG chat API < 10 seconds (dependent on AI provider)
- Document upload immediate response (vectorization async)

**Constraints**:
- File size < 10MB
- Must follow project's layered architecture
- Common layer cannot introduce Spring AI dependencies
- Spring AI configuration in Integration layer

**Scale/Scope**:
- Initial support for 1000+ documents
- Support for multiple document formats
- Per-document chunking with configurable chunk size

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

### Architecture Compliance (ALL PASS ✓)

| Constitution Requirement | Implementation Approach | Status |
|-------------------------|------------------------|--------|
| Layered Architecture | Web → Service → Integration → Facade/Common/DAL | ✓ PASS |
| Dependency Direction | Single direction: Web→Service→Integration, Service→DAL | ✓ PASS |
| Module Boundaries | Clear separation: Web (API), Service (logic), Integration (AI/External), DAL (DB), Facade (DTO) | ✓ PASS |
| Java 17 | Using Java 17 | ✓ PASS |
| Maven Build | Using existing Maven build | ✓ PASS |
| Spring Boot 3.2.5 | Using existing Spring Boot version | ✓ PASS |
| MyBatis | Using MyBatis-Plus 3.5.5 for Document entity with BaseMapper | ✓ PASS |
| PostgreSQL | Reusing existing PostgreSQL + pgvector | ✓ PASS |
| Lombok | Used for all PO/DTO entities | ✓ PASS |
| Package Structure | Following `com.enn.memory.*` convention | ✓ PASS |
| File Organization | No CLAUDE.md in subdirectories | ✓ PASS |
| Document Simplification | Single plan.md with organized sections | ✓ PASS |

**CONCLUSION**: All constitution requirements satisfied. No violations to justify.

## MyBatis-Plus Approach for Document Entity

**Decision**: Use MyBatis-Plus BaseMapper and annotations instead of custom MyBatis mapper XML for Document entity.

**Rationale**:
- Constitution requires MyBatis-Plus usage for all entities
- MyBatis-Plus BaseMapper provides automatic CRUD operations without custom SQL
- Reduces code complexity and maintenance burden
- Consistent with project's existing MyBatis-Plus setup
- No need for custom DocumentMapper.xml files

**Implementation Details**:
- `DocumentPO` extends `BaseMapper<DocumentPO>` via custom service
- Use MyBatis-Plus annotations: `@TableName`, `@TableId`, `@TableField`
- Automatic CRUD: `selectById`, `selectList`, `insert`, `update`, `delete`
- Use `QueryWrapper` and `LambdaQueryWrapper` for custom queries
- NO custom mapper XML needed for Document

**Files**:
- `DocumentPO.java` - Entity with MyBatis-Plus annotations (NOT extended to BaseMapper, service depends on IServce)
- `DocumentIService.java` - MyBatis-Plus IService interface (optional, for advanced queries)
- `DocumentServiceImpl.java` - MyBatis-Plus ServiceImpl (optional)

## Phase 0: Research

### Technology Choices Decisions

#### 1. Vector Database Strategy

**Decision**: Use PostgreSQL pgvector extension

**Rationale**:
- Reuses existing PostgreSQL infrastructure (constitution requires PostgreSQL)
- No additional database complexity or operations overhead
- pgvector is mature, widely adopted, and well-integrated with Spring AI
- Reduces operational costs compared to dedicated vector databases (Pinecone, Milvus, etc.)
- Supports full SQL capabilities alongside vector operations

**Alternatives Considered**:
- Milvus: Powerful standalone vector DB but adds operational complexity and infrastructure cost
- Pinecone: Managed service but incurs additional cost and external dependency
- Chroma: Lightweight but doesn't leverage existing PostgreSQL investment
- Memory-based: Not suitable for persistence and production use

#### 2. Document Parsing Library

**Decision**: Apache Tika

**Rationale**:
- Supports广泛的文档格式: PDF, DOCX, TXT, MD, HTML, etc.
- Mature, well-maintained Apache project
- Simple API for text extraction
- Excellent Spring integration support
- Lightweight dependency

**Alternatives Considered**:
- Apache POI: Good but limited MS Office formats, doesn't handle PDF
- iText PDF: PDF only, need multiple libs for different formats
- jsoup: HTML only, too limited
- Custom parsers: Would be complex, time-consuming, and error-prone

#### 3. Document Chunking Strategy

**Decision**: Spring AI TokenChunker with configurable chunk size

**Rationale**:
- Native Spring AI component that integrates seamlessly with EmbeddingModel
- Token-aware chunking (not just character count) for better semantic boundaries
- Configurable chunk size and overlap
- Supports metadata preservation
- Proven pattern in RAG implementations

**Alternatives Considered**:
- SemanticChunker: More sophisticated but significantly slower for initial implementation
- Fixed-size char chunks: Simple but can break at semantic boundaries
- Custom heuristic: Reinventing the wheel

#### 4. Embedding Model

**Decision**: Use same provider as ChatModel (e.g., OpenAI Embedding API)

**Rationale**:
- Consistency with existing ChatModel configuration
- Single API key to manage
- Well-documented Spring AI Integration
- High-quality vector representations
- Low operational complexity

**Alternatives Considered**:
- Local models (SentenceTransformers): Zero cost but requires GPU resources, more complex setup
- Other providers (Cohere, Anthropic): Good but would require additional configuration

#### 5. Async Processing Approach

**Decision**: Spring @Async with ThreadPoolTaskExecutor

**Rationale**:
- Spring-native async solution
- Configurable thread pool
- Easy integration with existing Spring stack
- Simple error handling and monitoring

**Alternatives Considered**:
- Kafka/RabbitMQ: Overkill for initial implementation, adds messaging infrastructure
- Reactive (Project Reactor): Would require significant refactoring of existing sync architecture
- Scheduled jobs: More complex, less responsive than async task

### Database Schema Design

#### Document Table (for PostgreSQL - Using MyBatis-Plus)

```sql
CREATE TABLE document (
    id BIGSERIAL PRIMARY KEY,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(512) NOT NULL,
    file_type VARCHAR(50) NOT NULL,
    file_size BIGINT NOT NULL,
    chunk_count INTEGER DEFAULT 0,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_document_status ON document(status);
CREATE INDEX idx_document_created_at ON document(created_at DESC);
```

#### Vector Store (pgvector extension)

Using Spring AI's VectorStore API with pgvector creates necessary schema automatically. Document chunks will be stored with:
- Vector column (embedding)
- Content column (text chunk)
- Metadata (document_id, chunk_index)

### API Interface Design

#### Document Management

```
POST   /v1/documents/upload       - Upload document (multipart/form-data)
GET    /v1/documents              - List documents
GET    /v1/documents/{id}         - Get document details
DELETE /v1/documents/{id}         - Delete document (and chunks)
GET    /v1/documents/{id}/status  - Get vectorization status
```

#### RAG Chat

```
POST   /v1/rag/chat               - RAG question & answer
```

#### Request/Response Examples

**Upload Request**:
```
POST /v1/documents/upload
Content-Type: multipart/form-data
file: <binary file data>
fileName: "contract.pdf" (optional)
```

**Upload Response**:
```json
{
  "id": 1,
  "fileName": "contract.pdf",
  "filePath": "/data/docs/2026/01/13/abc123.pdf",
  "fileType": "PDF",
  "fileSize": 1048576,
  "chunkCount": 0,
  "status": "PENDING",
  "createdAt": "2026-01-13T10:00:00Z"
}
```

**RAG Chat Request**:
```json
{
  "question": "What is the termination policy in the contract?",
  "topK": 5,
  "temperature": 0.5
}
```

**RAG Chat Response**:
```json
{
  "answer": "According to the contract, termination requires 30-day written notice...",
  "sources": [
    {
      "documentId": 1,
      "documentName": "contract.pdf",
      "chunkId": "doc1-chunk3",
      "chunkContent": "7. TERMIATION: Either party may terminate...",
      "similarity": 0.92
    }
  ],
  "model": "gpt-4",
  "latency": 2340,
  "retrievalLatency": 120
}
```

### Configuration Properties

```properties
# Spring AI VectorStore (PostgreSQL pgvector)
spring.ai.vectorstore.pgvector.index=hnsw
spring.ai.vectorstore.pgvector.dimension=1536
spring.ai.vectorstore.pgvector.distance-type=cosine

# Document Storage
memory.document.storage.location=${user.home}/.ai-enn-memory/documents
memory.document.max-size-mb=10
memory.document.chunk-size=1000
memory.document.chunk-overlap=200

# Async Processing
memory.async.thread-pool.core-size=4
memory.async.thread-pool.max-size=10
memory.async.thread-pool.queue-capacity=100
```

## Phase 1: Design

### Data Model

#### Document PO (DAL Layer - MyBatis-Plus)
```java
package com.enn.memory.dal.po;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("document")  // MyBatis-Plus annotation
public class DocumentPO {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("file_name")
    private String fileName;

    @TableField("file_path")
    private String filePath;

    @TableField("file_type")
    private String fileType;

    @TableField("file_size")
    private Long fileSize;

    @TableField("chunk_count")
    private Integer chunkCount;

    @TableField("status")
    private String status; // PENDING, PROCESSING, COMPLETED, FAILED

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
```

#### DocumentMapper (DAL Layer - MyBatis-Plus BaseMapper)
```java
package com.enn.memory.dal.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.enn.memory.dal.po.DocumentPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis-Plus BaseMapper provides automatic CRUD operations:
 * - insert(DocumentPO)
 * - deleteById(Serializable)
 * - updateById(DocumentPO)
 * - selectById(Serializable)
 * - selectList(Wrapper)
 * - selectCount(Wrapper)
 * - etc.
 */
@Mapper
public interface DocumentMapper extends BaseMapper<DocumentPO> {
    // Only custom queries needed here
    // Standard CRUD is provided by BaseMapper
}
```

#### DocumentChunk Entity (Integration Layer - for VectorStore)
```java
@Data
@Builder
public class DocumentChunk {
    private String id;
    private Long documentId;
    private String content;
    private Integer chunkIndex;
    private Map<String, Object> metadata;
}
```

#### UploadDocumentRequest (Facade)
```java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UploadDocumentRequest {
    @NotBlank(message = "File is required")
    private MultipartFile file;
    private String fileName;
}
```

#### DocumentResponse (Facade)
```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentResponse {
    private Long id;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private Integer chunkCount;
    private String status;
    private LocalDateTime createdAt;
}
```

#### RAGChatRequest (Facade)
```java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RAGChatRequest {
    @NotBlank(message = "Question is required")
    private String question;

    @NotNull(message = "topK is required")
    @Min(value = 1, message = "topK must be at least 1")
    @Max(value = 10, message = "topK must be at most 10")
    private Integer topK = 5;

    // Optional: override model parameters
    private String model;
    private Double temperature;
    private Integer maxTokens;
}
```

#### DocumentSource (Facade)
```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentSource {
    private Long documentId;
    private String documentName;
    private String chunkId;
    private String chunkContent;
    private Double similarity;
}
```

#### RAGChatResponse (Facade)
```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RAGChatResponse {
    private String answer;
    private List<DocumentSource> sources;
    private String model;
    private Long latency;
    private Long retrievalLatency;
}
```

### API Contracts (OpenAPI Specification)

#### Document Endpoints

**POST /v1/documents/upload**

```yaml
tags:
  - Document Management
summary: Upload a document
requestBody:
  required: true
  content:
    multipart/form-data:
      schema:
        type: object
        properties:
          file:
            type: string
            format: binary
          fileName:
            type: string
            description: Optional custom filename
responses:
  '200':
    description: Document uploaded successfully
    content:
      application/json:
        schema:
          $ref: '#/components/schemas/DocumentResponse'
  '400':
    description: Invalid file type or size
  '413':
    description: File size exceeds limit
```

**GET /v1/documents**

```yaml
tags:
  - Document Management
summary: List all documents
parameters:
  - name: status
    in: query
    schema:
      type: string
      enum: [PENDING, PROCESSING, COMPLETED, FAILED]
  - name: page
    in: query
    schema:
      type: integer
      default: 0
  - name: size
    in: query
    schema:
      type: integer
      default: 20
responses:
  '200':
    description: List of documents
    content:
      application/json:
        schema:
          type: object
          properties:
            documents:
              type: array
              items:
                $ref: '#/components/schemas/DocumentResponse'
            total:
              type: integer
```

**DELETE /v1/documents/{id}**

```yaml
tags:
  - Document Management
summary: Delete a document
parameters:
  - name: id
    in: path
    required: true
    schema:
      type: integer
responses:
  '204':
    description: Document deleted successfully
  '404':
    description: Document not found
```

#### RAG Chat Endpoint

**POST /v1/rag/chat**

```yaml
tags:
  - RAG Chat
summary: Ask a question with RAG
requestBody:
  required: true
  content:
    application/json:
      schema:
        $ref: '#/components/schemas/RAGChatRequest'
responses:
  '200':
    description: RAG response with answer and sources
    content:
      application/json:
        schema:
          $ref: '#/components/schemas/RAGChatResponse'
  '400':
    description: Invalid request parameters
  '404':
    description: No documents available for RAG
```

### Project Structure

#### Source Code

```text
ai-enn-memory-gateway-facade/src/main/java/com/enn/memory/facade/ai/
├── dto/
│   ├── ChatRequest.java              (existing)
│   ├── ChatResponse.java             (existing)
│   ├── RAGChatRequest.java           (new)
│   ├── RAGChatResponse.java          (new)
│   ├── DocumentSource.java           (new)
│   ├── UploadDocumentRequest.java    (new)
│   └── DocumentResponse.java         (new)
└── enums/
    └── DocumentStatus.java           (new)

ai-enn-memory-gateway-dal/src/main/java/com/enn/memory/dal/
├── po/
│   └── DocumentPO.java                   (new - MyBatis-Plus PO with annotations)
└── mapper/
    └── DocumentMapper.java                (new - MyBatis-Plus BaseMapper)

# NOTE: NO DocumentMapper.xml needed - BaseMapper provides CRUD automatically

ai-enn-memory-gateway-integration/src/main/java/com/enn/memory/integration/ai/
├── config/
│   ├── SpringAIConfig.java           (existing - update for RAG)
│   └── VectorStoreConfig.java         (new)
├── service/
│   ├── ChatAIService.java            (existing)
│   ├── DocumentParseService.java     (new)
│   ├── DocumentVectorService.java    (new)
│   └── VectorStoreService.java       (new)
└── entity/
    └── DocumentChunk.java            (new)

ai-enn-memory-gateway-service/ai-enn-memory-gateway-core-service/src/main/java/com/enn/memory/core/service/ai/
├── ChatCoreService.java              (existing)
├── RAGChatCoreService.java           (new)
└── DocumentCoreService.java          (new - uses BaseMapper via DocumentMapper)

ai-enn-memory-gateway-web/src/main/java/com/enn/memory/web/controller/
├── ChatController.java               (existing)
├── DocumentController.java           (new)
└── RAGChatController.java            (new)
```

**Structure Decision**:
- Following existing project structure and conventions
- DTOs in Facade layer (shared across modules)
- PO and MyBatis-Plus Mapper in DAL layer for database persistence
- Integration/AI configuration and services in Integration layer
- Business logic in core-service layer
- REST APIs in Web layer
- All module boundaries and dependency directions respected per constitution
- Using MyBatis-Plus BaseMapper - NO custom mapper XML files for Document

### Quickstart Guide

#### 1. Database Setup

Ensure PostgreSQL has pgvector extension:

```sql
CREATE EXTENSION IF NOT EXISTS vector;
```

Create document table (MyBatis-Plus will not auto-create):

```sql
CREATE TABLE document (
    id BIGSERIAL PRIMARY KEY,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(512) NOT NULL,
    file_type VARCHAR(50) NOT NULL,
    file_size BIGINT NOT NULL,
    chunk_count INTEGER DEFAULT 0,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_document_status ON document(status);
CREATE INDEX idx_document_created_at ON document(created_at DESC);
```

#### 2. Configuration

Add to `application.properties`:

```properties
# VectorStore (PostgreSQL pgvector)
spring.ai.vectorstore.pgvector.index=hnsw
spring.ai.vectorstore.pgvector.dimension=1536
spring.ai.vectorstore.pgvector.distance-type=cosine

# Document Storage
memory.document.storage.location=${user.home}/.ai-enn-memory/documents
memory.document.max-size-mb=10
memory.document.chunk-size=1000
memory.document.chunk-overlap=200

# Async Processing
memory.async.thread-pool.core-size=4
memory.async.thread-pool.max-size=10
memory.async.thread-pool.queue-capacity=100
```

#### 3. Usage Examples

**Upload a document**:
```bash
curl -X POST http://localhost:8080/v1/documents/upload \
  -F "file=@/path/to/document.pdf"
```

**List documents**:
```bash
curl http://localhost:8080/v1/documents
```

**Ask a RAG question**:
```bash
curl -X POST http://localhost:8080/v1/rag/chat \
  -H "Content-Type: application/json" \
  -d '{"question": "What is the termination policy?", "topK": 5}'
```

**Delete a document**:
```bash
curl -X DELETE http://localhost:8080/v1/documents/1
```

## Constitution Re-Check (Post-Design)

*Re-verifying constitution compliance after Phase 1 design*

| Constitution Requirement | Post-Design Verification | Status |
|-------------------------|--------------------------|--------|
| Layered Architecture | Web → Service → Integration → Facade/Common/DAL maintained | ✓ PASS |
| Dependency Direction | No circular dependencies, flow follows direction rules | ✓ PASS |
| Module Boundaries | Each module has single clear responsibility | ✓ PASS |
| Java 17 | All code uses Java 17 | ✓ PASS |
| Maven | Follows existing Maven structure | ✓ PASS |
| Spring Boot 3.2.5 | Uses existing Spring Boot version | ✓ PASS |
| MyBatis-Plus | DocumentPO uses MyBatis-Plus annotations, DocumentMapper extends BaseMapper | ✓ PASS |
| PostgreSQL | Uses PostgreSQL + pgvector | ✓ PASS |
| Lombok | All PO/DTO use Lombok annotations | ✓ PASS |
| Package Structure | Follows `com.enn.memory.*` convention | ✓ PASS |
| File Organization | No CLAUDE.md in subdirectories planned | ✓ PASS |
| Document Simplification | Single plan.md with all content organized | ✓ PASS |

**CONCLUSION**: All constitution requirements still satisfied. No violations in design phase.

## Implementation Phases

### Phase A: Setup and Configuration (已通过现有功能完成)
This phase is complete as the Spring AI ChatModel feature already exists.

### Phase B: Document Management Data Layer (MyBatis-Plus)
1. Create Document PO with MyBatis-Plus annotations (@TableName, @TableId, @TableField)
2. Create DocumentMapper extending BaseMapper<DocumentPO> (NO custom XML)
3. Create document table schema in database
4. Use QueryWrapper for custom queries in service layer

### Phase C: RAG Integration Layer
1. Add Apache Tika and Spring AI VectorStore dependencies
2. Configure PostgreSQL pgvector VectorStore
3. Create DocumentParseService (Apache Tika integration)
4. Create DocumentVectorService (EmbeddingModel + chunking)
5. Create VectorStoreService (vector operations)

### Phase D: RAG Service Layer
1. Create DocumentCoreService for document management logic
2. Create RAGChatCoreService for RAG chat logic
3. Implement async document vectorization
4. Integrate vector retrieval with ChatModel

### Phase E: Facade Layer
1. Create RAG DTOs (Request/Response)
2. Create DocumentSource DTO
3. Create DocumentStatus enum
4. Create UploadDocumentRequest

### Phase F: Web Layer
1. Create DocumentController (upload, list, delete)
2. Update ChatController or create RAGChatController
3. Implement request validation
4. Implement exception handling

### Phase G: Testing and Polish
1. Unit tests for document parsing
2. Unit tests for vectorization
3. Integration tests for RAG chat
4. Performance testing for vector retrieval
5. Add logging and monitoring
6. Update documentation

## Dependencies to Add

```xml
<!-- In integration module pom.xml -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-pgvector-store-spring-boot-starter</artifactId>
</dependency>
<dependency>
    <groupId>org.apache.tika</groupId>
    <artifactId>tika-core</artifactId>
</dependency>
<dependency>
    <groupId>org.apache.tika</groupId>
    <artifactId>tika-parsers-standard-package</artifactId>
</dependency>
```

```xml
<!-- In parent pom.xml dependencyManagement -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-bom</artifactId>
    <version>1.0.0-M5</version>
    <type>pom</type>
    <scope>import</scope>
</dependency>
```
