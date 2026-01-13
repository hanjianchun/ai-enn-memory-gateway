# Feature Specification: Spring AI ChatModel Q&A & RAG

**Feature Branch**: `002-spring-ai-chatmodel`
**Created**: 2026-01-12
**Updated**: 2026-01-13
**Status**: Extended
**Input**: 使用Spring AI最新版本，调用ChatModel完成一个简单的问答功能；扩展支持基于本地文档的RAG问答系统

## User Scenarios & Testing (mandatory)

### User Story 1 - Spring AI 依赖引入 (Priority: P1)

引入 Spring AI 最新版本的依赖，配置 ChatModel 自动装配，建立 Spring AI 基础框架。

**Why this priority**: Spring AI 是实现 AI 功能的核心依赖，必须首先引入和配置。

**Independent Test**: 引入依赖后应用能够正常启动，ChatModel Bean 能够正确创建和注入。

**Acceptance Scenarios**:

1. **Given** Spring AI 依赖已配置，**When** 应用启动，**Then** Spring AI 自动配置生效
2. **Given** ChatModel 已注入，**When** 调用方法，**Then** 能够获得 ChatModel 实例

---

### User Story 2 - 问答 API 实现 (Priority: P2)

通过 HTTP API 接收用户问题，调用 ChatModel 进行问答，返回 AI 回复。

**Why this priority**: 这是用户与 AI 系统交互的主要入口，是核心业务功能。

**Independent Test**: 发送问答请求能够返回 AI 响应。

**Acceptance Scenarios**:

1. **Given** 用户提交问题，**When** 调用问答 API，**Then** 返回 AI 的回答文本
2. **Given** 问题为空，**When** 调用问答 API，**Then** 返回适当的错误响应
3. **Given** ChatModel 响应超时，**When** 调用问答 API，**Then** 返回超时错误而非服务崩潰

---

### User Story 3 - AI 提供商配置 (Priority: P2)

配置 AI 提供商（如 OpenAI、Azure OpenAI 等）的 API Key 和模型参数。

**Why this priority**: 需要连接实际的 AI 服务才能提供问答功能。

**Independent Test**: 配置正确的 API Key 后，ChatModel 能够成功调用 AI 服务。

**Acceptance Scenarios**:

1. **Given** API Key 已配置，**When** 调用 ChatModel，**Then** 成功连接 AI 提供商
2. **Given** API Key 无效，**When** 调用 ChatModel，**Then** 返回认证错误
3. **Given** 模型参数已配置，**When** 调用 ChatModel，**Then** 使用配置的模型参数

---

### User Story 4 - 文档上传与管理 (Priority: P1)

支持上传本地文档文件（PDF、TXT、MD、DOCX等格式），并对文档进行管理和存储。

**Why this priority**: RAG系统需要文档作为知识库基础，必须先建立文档管理能力。

**Independent Test**: 上传文档后能够成功存储和查询文档元数据。

**Acceptance Scenarios**:

1. **Given** 用户上传文档，**When** 调用上传API，**Then** 文档成功存储并返回文档ID
2. **Given** 文档已上传，**When** 查询文档列表，**Then** 返回所有已上传文档的元数据
3. **Given** 文档已上传，**When** 删除文档，**Then** 文档及其向量数据被清除
4. **Given** 用户上传不支持的文件类型，**When** 调用上传API，**Then** 返回格式错误
5. **Given** 文件过大，**When** 调用上传API，**Then** 返回文件大小超限错误

---

### User Story 5 - 文档向量化与索引 (Priority: P1)

对上传的文档进行智能分块，将文本转换为向量表示并存储到向量数据库中。

**Why this priority**: 向量化是RAG检索的核心功能，没有向量化无法实现语义检索。

**Independent Test**: 上传文档后能够成功生成向量并存储。

**Acceptance Scenarios**:

1. **Given** 文档已上传，**When** 文件处理器被触发，**Then** 文档被正确分块
2. **Given** 文档块已生成，**When** 调用向量化服务，**Then** 返回文档块的向量表示
3. **Given** 向量已生成，**When** 存储到向量数据库，**Then** 能够成功检索到该向量
4. **Given** 同一文档重新上传，**When** 处理完成，**Then** 旧的向量数据被更新

---

### User Story 6 - RAG 问答 API 实现 (Priority: P1)

提供基于本地文档的RAG问答API，能够根据用户问题检索相关文档片段，并利用检索到的上下文生成准确的答案。

**Why this priority**: 这是RAG系统的核心功能，实现端到端的问答流程。

**Independent Test**: 提出与文档相关的问题，能够返回基于文档内容的答案。

**Acceptance Scenarios**:

1. **Given** 文档已上传并向量化，**When** 用户提交相关问题，**Then** 返回基于文档的准确答案
2. **Given** 用户提交问题，**When** RAG系统检索，**Then** 返回答案及引用的文档片段来源
3. **Given** 问题与文档内容无关，**When** 调用RAG API，**Then** 返回"未找到相关信息"的提示
4. **Given** 多个文档包含相关信息，**When** RAG系统检索，**Then** 综合多个文档片段生成答案
5. **Given** 向量数据库中没有文档，**When** 调用RAG API，**Then** 返回提示用户先上传文档

---

## Requirements (mandatory)

### Functional Requirements

#### ChatModel Q&A (原有功能)
- **FR-001**: 引入 Spring AI 最新版本依赖（推荐 1.0.0-M5 或更新版本）
- **FR-002**: 配置 AI 提供商（OpenAI 或其他兼容提供商）
- **FR-003**: 创建 Chat API 服务类
- **FR-004**: 创建问答请求/响应 DTO
- **FR-005**: 创建问答 REST API 端点
- **FR-006**: 实现基本参数配置（模型选择、温度、maxTokens 等）
- **FR-007**: 实现请求参数验证
- **FR-008**: 实现异常处理（认证错误、超时等）

#### RAG 文档管理 (新增)
- **FR-009**: 引入向量数据库依赖（推荐 Spring AI VectorStore，支持 PostgreSQL pgvector 或内存向量存储）
- **FR-010**: 引入文档解析依赖（支持 PDF、TXT、MD、DOCX 格式）
- **FR-011**: 引入 Tika 或 Apache POI 等文档解析库
- **FR-012**: 创建文档上传/删除/列表 API
- **FR-013**: 创建文档元数据存储（Document PO）
- **FR-014**: 创建文档管理请求/响应 DTO
- **FR-015**: 实现文件存储服务（本地文件系统或云存储）
- **FR-016**: 实现文件类型验证
- **FR-017**: 实现文件大小限制

#### RAG 向量化 (新增)
- **FR-018**: 配置向量存储（VectorStore）
- **FR-019**: 配置文本分块策略（TokenChunker 或 SemanticChunker）
- **FR-020**: 创建文档向量化服务
- **FR-021**: 实现文档文本提取
- **FR-022**: 实现文档分块逻辑
- **FR-023**: 实现文档块向量化
- **FR-024**: 实现向量存储和检索
- **FR-025**: 支持文档向量化异步处理

#### RAG 问答 (新增)
- **FR-026**: 创建 RAG 问答服务
- **FR-027**: 创建 RAG 问答请求/响应 DTO（包含引用来源）
- **FR-028**: 实现 RAG 问答 REST API 端点
- **FR-029**: 实现问题向量化
- **FR-030**: 实现相似度检索（top-k检索）
- **FR-031**: 实现基于检索上下文的Prompt构建
- **FR-032**: 集成 ChatModel 生成带上下文的答案
- **FR-033**: 实现答案来源标注（返回引用的文档块ID和文档ID）

### Non-Functional Requirements

- **NFR-001**: 遵循项目分层架构和依赖方向
- **NFR-002**: API 响应时间 < 10 秒（取决于 AI 提供商）
- **NFR-003**: Common 层不引入 Spring AI 依赖
- **NFR-004**: 集成层负责 Spring AI 配置和提供商调用
- **NFR-005**: 向量检索响应时间 < 1 秒
- **NFR-006**: 支持文档文件大小 < 10MB
- **NFR-007**: 文档向量化支持异步处理，避免阻塞主流程
- **NFR-008**: 向量存储使用项目现有 PostgreSQL（通过 pgvector 扩展）

### Key Entities

#### ChatModel Q&A 实体 (原有)
- **ChatRequest**: 问答请求
  - question (String): 用户问题
  - optional parameters: model, temperature, maxTokens

- **ChatResponse**: 问答响应
  - answer (String): AI 回答
  - model (String): 使用的模型
  - latency (Long): 响应时间（毫秒）

#### RAG 文档管理实体 (新增)
- **Document**: 文档元数据
  - id (Long): 文档ID
  - fileName (String): 原始文件名
  - filePath (String): 文件存储路径
  - fileType (String): 文件类型（PDF, TXT, MD, DOCX）
  - fileSize (Long): 文件大小（字节）
  - chunkCount (Integer): 文档分块数量
  - status (String): 处理状态（PENDING, PROCESSING, COMPLETED, FAILED）
  - createdAt (LocalDateTime): 创建时间
  - updatedAt (LocalDateTime): 更新时间

- **DocumentChunk**: 文档块（用于向量存储）
  - id (String): 文档块ID
  - documentId (Long): 关联的文档ID
  - content (String): 文档块文本内容
  - chunkIndex (Integer): 文档块在原文档中的序号
  - metadata (Map<String, Object>): 元数据（如页码、章节等）

- **UploadDocumentRequest**: 文档上传请求
  - file: 文件数据（MultipartFile）
  - fileName (String): 文件名（可选，如不提供则使用原始文件名）

- **DocumentResponse**: 文档信息响应
  - id (Long): 文档ID
  - fileName (String): 文件名
  - fileType (String): 文件类型
  - fileSize (Long): 文件大小
  - chunkCount (Integer): 分块数量
  - status (String): 处理状态
  - createdAt (LocalDateTime): 创建时间

- **DocumentListResponse**: 文档列表响应
  - documents (List<DocumentResponse>): 文档列表
  - total (Integer): 总数

#### RAG 问答实体 (新增)
- **RAGChatRequest**: RAG问答请求
  - question (String): 用户问题
  - topK (Integer): 检索的文档块数量（默认5）
  - optional parameters: model, temperature, maxTokens

- **DocumentSource**: 文档来源信息
  - documentId (Long): 文档ID
  - documentName (String): 文档名
  - chunkId (String): 文档块ID
  - chunkContent (String): 文档块内容摘要
  - similarity (Double): 相似度分数

- **RAGChatResponse**: RAG问答响应
  - answer (String): AI生成的答案
  - sources (List<DocumentSource>): 引用的文档来源
  - model (String): 使用的模型
  - latency (Long): 响应时间（毫秒）
  - retrievalLatency (Long): 检索耗时（毫秒）

## Success Criteria (mandatory)

### Measurable Outcomes

#### ChatModel Q&A (原有功能)
- **SC-001**: Spring AI 依赖成功引入，应用正常启动
- **SC-002**: ChatModel 能够正确创建和注入
- **SC-003**: 问答 API 能够成功返回 AI 回复
- **SC-004**: 遵循项目技术规范和依赖方向原则
- **SC-005**: 异常情况能够妥善处理，不会导致服务崩潰

#### RAG 系统 (新增功能)
- **SC-006**: 文档能够成功上传并存储到文件系统
- **SC-007**: 文档元数据能够正确存储到数据库
- **SC-008**: 文档能够被正确分块和向量化
- **SC-009**: 向量能够存储到 PostgreSQL pgvector 扩展
- **SC-010**: 能够基于问题检索到相关的文档块
- **SC-011**: RAG API 能够返回基于文档上下文的准确答案
- **SC-012**: RAG API 能够正确返回答案来源（引用的文档信息）
- **SC-013**: 文档删除能够清除文件、元数据和向量数据
- **SC-014**: 向量检索响应时间 < 1 秒
- **SC-015**: 文档向量化支持异步处理，不影响用户体验

## Architecture Compliance (mandatory)

### ChatModel Q&A 架构 (原有)
- Spring AI 配置和调用放在 Integration 层
- Web 层通过调用 Service 层使用 AI 功能
- 遵循项目分层架构和模块边界原则
- Common 层不引入 Spring AI 依赖

### RAG 系统架构 (新增)
- **文档存储**: 使用本地文件系统存储原始文档文件
- **文档元数据**: 使用 DAL 层 PostgreSQL 存储 Document PO
- **向量存储**: 集成层使用 Spring AI VectorStore 集成 PostgreSQL pgvector
- **文件解析**: 集成层使用 Apache Tika 进行多格式文档解析
- **文档分块**: 集成层使用 Spring AI 文档分块器（TokenChunker）
- **文档向量化**: 集成层调用 EmbeddingModel 进行向量转换
- **向量化处理**: 业务层（core-service）实现异步处理逻辑
- **RAG 问答**: 业务层整合向量检索和 ChatModel 生成答案
- **依赖方向**:
  - Web → Service (core-service) → Integration → Facade/Common
  - Service → DAL (存储文档元数据)
  - Integration → Facade/Common
  - Integration → Spring AI VectorStore & EmbeddingModel
