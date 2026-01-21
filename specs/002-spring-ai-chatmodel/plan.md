# Implementation Plan: Spring AI Tool Calling Migration to @Tool Annotation

**Branch**: `002-spring-ai-chatmodel` | **Date**: 2026-01-13 | **Spec**: [spec.md](./spec.md)
**Input**: Migrate tool calling from manual FunctionCallback registration to Spring AI 1.1.2 native @Tool annotation support

## Summary

This plan describes the migration from manual FunctionCallback registration (Phase 15-25) to Spring AI 1.1.2's native @Tool annotation support. The migration will:
1. Leverage Spring AI 1.1.2's declarative @Tool annotation for function calling
2. Remove custom FunctionCallbackRegistry code (native auto-discovery)
3. Simplify ToolCallingAIService to use ChatModel's built-in tool calling capabilities
4. Update existing tests to work with @Tool annotation approach
5. Maintain backward compatibility with existing API contracts

**Technical Approach**: Spring AI 1.1.2 provides native @Tool annotation support that automatically registers tool methods and handles AI-implicit tool invocation without manual registration. This eliminates ~500 lines of custom registry code and keyword detection logic.

## Technical Context

**Language/Version**: Java 17 (per constitution)
**Primary Dependencies**: Spring AI 1.1.2, Spring Boot 3.4.2, Lombok 1.18.30, MyBatis-Plus 3.5.5
**Storage**: PostgreSQL with pgvector extension (for RAG)
**Testing**: JUnit 5, Mockito, Spring Boot Test, Maven Surefire
**Target Platform**: Linux server (dockerized deployment)
**Project Type**: Multi-module Spring Boot microservice
**Performance Goals**: Tool invocation <100ms, AI response <10s, Vector retrieval <1s
**Scale/Scope**: 10 modules, 3 tools (DateTime, Calculator, ExternalService), existing 33 passing tests

**Key Context from Existing Implementation**:
- Current: Manual FunctionCallbackRegistry auto-discovers @Component tools via reflection
- Current: ToolCallingAIService uses keyword-based detection (e.g., "time", "calculate" in question)
- Current: 33 passing unit tests for registry-based approach
- Target: Spring AI 1.1.2 @Tool annotation handles auto-discovery and AI-implicit invocation

## Constitution Check

*GATE: Must pass before implementation. Re-checked after design.*

### Constitution Principles Compliance

| Principle | Status | Notes |
|-----------|--------|-------|
| **分层架构** | ✅ PASS | Spring AI and @Tool annotations remain in integration layer. Web/Service layers unchanged. |
| **依赖方向** | ✅ PASS | Web → Service → Integration → Facade/Common flow maintained. No new dependencies introduced. |
| **模块边界** | ✅ PASS | Tools remain in integration/ai/tool/ package. No new modules or boundary violations. |
| **技术标准** | ✅ PASS | Java 17, Maven, Spring Boot, MyBatis used. Spring AI 1.1.2 is within standards. |
| **包结构** | ✅ PASS | Tool classes stay in `com.enn.memory.integration.ai.tool`, follows conventions. |
| **Lombok注解** | ✅ PASS | Existing DTOs and POs use Lombok (@Data, @Builder). Tool classes will use Lombok. |
| **文件组织** | ✅ PASS | No new CLAUDE.md files created in subdirectories. Only plan.md updated. |
| **文档简化** | ✅ PASS | Single plan.md file generated for migration (per constitution rule). |

### Dependency Management Check

```
Current BOM: Spring AI 1.1.2 (in parent pom.xml)
Target: Spring AI 1.1.2 (native @Tool available)

Versions conflicting:
- spring-ai-pgvector-store-spring-boot-starter: 1.0.0-M5 (parent pom line 109)
- spring-ai-openai-spring-boot-starter: 1.0.0-M6 (parent pom line 114)

ACTION REQUIRED: Remove explicit versions for pgvector and openai starters.
BOM 1.1.2 will manage versions automatically.
```

### Architecture Risk Assessment

**Low Risk**:
- @Tool annotation is declarative and non-invasive
- Existing tool method signatures compatible (public methods with return types)
- API contracts (DTOs, controllers) unchanged
- Tests can be refactored without breaking logic

**Moderate Complexity**:
- Remove FunctionCallbackRegistry (5 files, ~500 LOC)
- Simplify ToolCallingAIService (keyword detection removal)
- Update 33 existing tests to work with new approach
- Update documentation migration guide

**No Constitution Violations → Implementation Approved**

## Complexity Tracking

*No constitution violations requiring justification.*

## Project Structure

### Documentation (this feature)

```text
specs/002-spring-ai-chatmodel/
├── plan.md              # This file (@Tool migration plan)
├── spec.md              # Feature spec (ChatModel Q&A & RAG & Tool Calling)
└── tasks.md             # Existing tasks (T001-T368, will add new tasks)
```

### Source Code (repository root)

**Structure Decision**: Multi-module Spring Boot project with clear layer separation.

```text
ai-enn-memory-gateway/
├── ai-enn-memory-gateway-web/         # REST API controllers
│   └── src/main/java/com/enn/memory/web/controller/
│       ├── ChatController.java          # ChatModel Q&A (existing)
│       ├── DocumentController.java      # RAG document management (existing)
│       ├── RAGChatController.java       # RAG Q&A API (existing)
│       └── ToolCallingController.java   # Tool calling API (UNCHANGED - DTOs same)
│
├── ai-enn-memory-gateway-service/      # Business logic layer
│   ├── ai-enn-memory-gateway-core-service/
│   │   └── src/main/java/com/enn/memory/core/service/ai/
│   │       ├── ChatAIService.java          # ChatModel Q&A service (existing)
│   │       ├── DocumentCoreService.java    # Document management service (existing)
│   │       ├── RAGChatCoreService.java     # RAG Q&A service (existing)
│   │       └── ToolCallingCoreService.java # Tool calling service (UNCHANGED - business logic same)
│   │
│   └── ai-enn-memory-gateway-biz-service/  # Domain-specific services (existing)
│
├── ai-enn-memory-gateway-integration/  # External system integration
│   └── src/main/java/com/enn/memory/integration/ai/
│       ├── config/                         # Configuration classes (existing)
│       │   └── VectorStoreConfig.java      # PostgreSQL pgvector config (existing)
│       │
│       ├── entity/                         # Integration entities (existing)
│       │   └── DocumentChunk.java          # Vector storage entity (existing)
│       │
│       ├── registry/                       # Tool registry (TO BE REMOVED)
│       │   └── FunctionCallbackRegistry.java  # Custom registry (DELETE)
│       │
│       ├── service/                        # Integration services
│       │   ├── ChatAIService.java          # ChatModel integration (existing)
│       │   ├── DocumentParseService.java   # Apache Tika parsing (existing)
│       │   ├── DocumentVectorService.java  # Chunking & vectorization (existing)
│       │   ├── VectorStoreService.java     # PgVectorStore wrapper (existing)
│       │   ├── DocumentStorageService.java # File system storage (existing)
│       │   └── ToolCallingAIService.java   # Tool calling service (REFACTOR - use @Tool)
│       │
│       ├── tool/                           # Tool implementations (@Component beans)
│       │   ├── DateTimeTool.java           # Current datetime (ADD @Tool annotation)
│       │   ├── CalculatorTool.java         # Arithmetic operations (ADD @Tool annotation)
│       │   └── ExternalServiceTool.java    # Mock external API (ADD @Tool annotation)
│       │
│       └── test/                           # Unit tests
│           ├── java/com/enn/memory/integration/ai/
│           │   ├── service/
│           │   │   └── ToolCallingAIServiceWithRegistryTest.java (REFACTOR - remove registry)
│           │   └── registry/
│           │       └── FunctionCallbackRegistryTest.java (DELETE - registry removed)
│           └── resources/                    # Test resources (existing)
│
├── ai-enn-memory-gateway-dal/            # Data Access Layer (existing)
│   └── src/main/java/com/enn/memory/dal/
│       ├── mapper/
│       │   └── DocumentMapper.java         # MyBatis-Plus mapper for RAG (existing)
│       └── po/
│           └── DocumentPO.java            # Document entity for RAG (existing)
│
├── ai-enn-memory-gateway-facade/         # DTOs and contracts (existing)
│   └── src/main/java/com/enn/memory/facade/ai/dto/
│       ├── ChatRequest.java               # ChatModel Q&A request (existing)
│       ├── ChatResponse.java              # ChatModel Q&A response (existing)
│       ├── UploadDocumentRequest.java     # Document upload request (existing)
│       ├── DocumentResponse.java          # Document response (existing)
│       ├── DocumentListResponse.java      # Document list response (existing)
│       ├── RAGChatRequest.java            # RAG Q&A request (existing)
│       ├── RAGChatResponse.java           # RAG Q&A response (existing)
│       ├── DocumentSource.java            # RAG citation source (existing)
│       ├── ToolCallingRequest.java        # Tool calling request (existing - UNCHANGED)
│       ├── ToolCallingResponse.java       # Tool calling response (existing - UNCHANGED)
│       ├── ToolCallResult.java            # Tool execution result (existing - UNCHANGED)
│       └── tool/                          # Tool-specific DTOs (existing)
│           ├── DateTimeResponse.java      # DateTime tool response (existing)
│           ├── CalculatorRequest.java     # Calculator tool request (existing)
│           └── CalculatorResponse.java    # Calculator tool response (existing)
│
├── ai-enn-memory-gateway-common/         # Shared utilities (existing)
├── ai-enn-memory-gateway-starter/        # Application entry point (existing)
├── ai-enn-memory-gateway-processor/      # Workflow processors (existing)
└── pom.xml                               # Parent POM with Spring AI BOM 1.1.2 (UPDATE versions)
```

**Key Changes**:
1. **Remove**: `FunctionCallbackRegistry` (1 class, ~150 LOC)
2. **Remove**: `FunctionCallbackRegistryTest` (1 test file, 15 tests)
3. **Refactor**: `ToolCallingAIService` (simplify from ~300 LOC to ~100 LOC)
4. **Add**: `@Tool` annotations to 3 tool classes (DateTimeTool, CalculatorTool, ExternalServiceTool)
5. **Refactor**: `ToolCallingAIServiceWithRegistryTest` (simplify from 17 tests to ~5 tests)
6. **Update**: Parent pom.xml to remove explicit Spring AI starter versions (let BOM manage)
7. **Update**: integration module README with @Tool examples

## Migration Research

### Spring AI 1.1.2 @Tool Annotation Capabilities

**Key Features**:
- **Declarative Registration**: `@Tool(description = "...")` on any public method in a @Component bean
- **Auto-Discovery**: Spring AI automatically scans for @Tool methods and registers them
- **Multi-Variant Return**: Supports String, POJO, void return types
- **AI-Implicit Invocation**: GPT-4/Claude models automatically decide which tools to call
- **Multi-Parameter Methods**: Supports methods with multiple parameters (annotated types)
- **Method Overloading**: Multiple @Tool methods with same name but different parameters
- **Type Hints**: Optional JSON Schema for complex parameters

**Example Usage** (from Spring AI docs):
```java
@Component
public class DateTimeTool {

    @Tool("Get the current date and time")
    public String getCurrentDateTime() {
        return LocalDateTime.now().toString();
    }

    @Tool("Get current date in specific format")
    public String getCurrentDateTimeFormatted(@ToolParam(description = "Date format pattern") String format) {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern(format));
    }
}
```

**ChatModel Integration**:
```java
@Service
public class ToolCallingAIService {
    private final ChatModel chatModel;

    public String toolChat(String question, List<ToolCallResult> toolCallResults) {
        // Spring AI auto-discovers @Tool methods and provides them to ChatModel
        ChatResponse response = chatModel.call(
            new Prompt(question, ChatOptions.builder().build())
        );

        // Multi-turn workflow handled automatically by ChatModel
        handleToolCalls(response, toolCallResults);

        return response.getResult().getOutput().getText();
    }
}
```

### Migration Approach Comparison

| Aspect | Current (Phase 19-25) | Target (@Tool annotation) |
|--------|----------------------|---------------------------|
| Tool Registration | Manual FunctionCallbackRegistry | Auto-discovered via @Tool |
| Tool Detection | Keyword-based (e.g., "time", "calculate") | AI-decided via GPT-4/Claude |
| Multi-turn Support | Manual recursion tracking | Built-in ChatModel support |
| Code Size | ~800 LOC (registry + service) | ~100 LOC (service only) |
| Test Count | 33 tests (registry + service) | ~5 tests (service only) |
| Complexity | High (reflection, key collisions) | Low (declarative annotation) |

### Backward Compatibility

DTOs and APIs remain unchanged:
- `ToolCallingRequest`, `ToolCallingResponse`, `ToolCallResult` unchanged
- `ToolCallingCoreService` unchanged (business logic same)
- `ToolCallingController` unchanged (REST API same)
- Only internal implementation changes in integration layer

### Spring AI Version Compatibility

| Version | @Tool Support | FunctionCallback | Status |
|---------|---------------|------------------|--------|
| 1.0.0-M5 | ❌ No | Manual only | Current implementation |
| 1.0.0-M6 | Partial | Manual + Annotation | Preview |
| 1.1.0-M1 | Beta | Manual + Annotation | Stable beta |
| 1.1.2 | ✅ Full | Annotation preferred | Target version |

**Action**: Spring AI BOM 1.1.2 requires removing explicit `<version>` for starters in parent pom.xml.

## Phase 26-27: Migration Implementation Plan

### Phase 26: Update Dependencies (Pre-Migration)

**Purpose**: Ensure Spring AI 1.1.2 dependency versions are correctly managed by BOM.

**Tasks**:
- [T369] Remove explicit version for `spring-ai-pgvector-store-spring-boot-starter` in parent pom.xml
- [T370] Remove explicit version for `spring-ai-openai-spring-boot-starter` in parent pom.xml
- [T371] Run `mvn clean compile` to verify BOM-managed versions resolve correctly
- [T372] Verify `mvn dependency:tree` shows Spring AI 1.1.2 for all starters

**Outcome**: Spring AI versions managed by BOM 1.1.2, ready for @Tool annotation usage.

### Phase 27: Migrate Tool Classes to @Tool Annotation

**Purpose**: Replace manual tool metadata with declarative @Tool annotations.

**Tasks**:
- [T373] Add `@Tool` annotation to `DateTimeTool.getCurrentDateTime()` method
- [T374] Update `DateTimeTool.getCurrentDateTime()` return type or add description in @Tool
- [T375] Remove `getName()` and `getDescription()` methods from DateTimeTool (replaced by @Tool)
- [T376] Add `@Tool` annotation to `CalculatorTool.calculate()` method
- [T377] Update `CalculatorTool.calculate()` with parameter descriptions via @ToolParams (if needed)
- [T378] Remove `getName()` and `getDescription()` methods from CalculatorTool
- [T379] Add `@Tool` annotation to `ExternalServiceTool.getExternalApiData()` method
- [T380] Remove `getName()` and `getDescription()` methods from ExternalServiceTool
- [T381] Add parameter validation annotations (@NotBlank, @NotNull) to tool methods (if needed)
- [T382] Run `mvn clean compile -pl ai-enn-memory-gateway-integration` to verify tool classes compile

**Outcome**: All tool classes use declarative @Tool annotation, auto-discoverable by Spring AI.

### Phase 28: Refactor ToolCallingAIService (Simplify)

**Purpose**: Remove manual FunctionCallbackRegistry and keyword detection, use native ChatModel tool calling.

**Tasks**:
- [T383] Remove `FunctionCallbackRegistry` dependency injection from ToolCallingAIService
- [T384] Remove `detectAndCallToolsWithRegistry()` method (keyword-based detection)
- [T385] Remove `executeToolWithTracking()` method (manual tool execution)
- [T386] Remove `extractNumber()` and `detectOperation()` helper methods (keyword parsing)
- [T387] Simplify `toolChat()` to use ChatModel's built-in tool calling capability
- [T388] Implement `handleToolCalls()` to track tool execution from ChatModel response
- [T389] Add tool execution time measurement in handleToolCalls()
- [T390] Update logging for @Tool-based tool invocation (instead of registry)
- [T391] Remove `getExecutedToolCalls()` and `clearToolCallHistory()` methods (if not needed)
- [T392] Run `mvn clean compile -pl ai-enn-memory-gateway-integration` to verify service builds
- [T393] Compile full project: `mvn clean install -DskipTests` (verify no compilation errors)

**Expected Line Count Reduction**: ToolCallingAIService ~315 LOC → ~100 LOC

**Outcome**: Simplified service leveraging ChatModel's native tool calling.

### Phase 29: Remove FunctionCallbackRegistry

**Purpose**: Delete custom registry code and tests (no longer needed with @Tool annotation).

**Tasks**:
- [T394] Delete `FunctionCallbackRegistry.java` from `ai-enn-memory-gateway-integration/src/main/java/com/enn/memory/integration/ai/registry/`
- [T395] Delete `registry` package directory if empty
- [T396] Delete `FunctionCallbackRegistryTest.java` from integration module tests
- [T397] Remove `FunctionCallbackRegistry` import from any service classes
- [T398] Verify no references to `registry` package remain: `grep -r "FunctionCallbackRegistry" ai-enn-memory-gateway-integration/`
- [T399] Run `mvn clean compile -pl ai-enn-memory-gateway-integration` to verify clean build

**Expected Removal**: ~150 LOC (registry) + ~200 LOC (tests) = ~350 LOC

**Outcome**: Custom registry code removed, @Tool annotation handles auto-discovery.

### Phase 30: Refactor Tests for @Tool Annotation

**Purpose**: Update existing tests to work with simplified service and @Tool annotation approach.

**Tasks**:
- [T400] Refactor `ToolCallingAIServiceWithRegistryTest.java` → rename to `ToolCallingAIServiceWithToolAnnotationTest.java`
- [T401] Remove `FunctionCallbackRegistry` mock references from test setup
- [T402] Remove tests for tool discovery (no longer relevant with @Tool auto-discovery)
- [T403] Remove tests for manual tool execution (tests no longer needed)
- [T404] Add test for `toolChat()` with DateTimeTool invocation (AI decides to call tool)
- [T405] Add test for `toolChat()` with CalculatorTool invocation (AI decides to call tool)
- [T406] Add test for multi-turn workflow (AI calls tools, gets results, provides answer)
- [T407] Add test for tool execution error handling
- [T408] Verify test count reduction (~17 tests → ~5 tests)
- [T409] Run tests: `mvn test -pl ai-enn-memory-gateway-integration`
- [T410] Fix any failing tests

**Outcome**: ~5 focused tests for @Tool-based tool calling.

### Phase 31: Update Integration Module Documentation

**Purpose**: Document new @Tool annotation approach and remove FunctionCallbackRegistry references.

**Tasks**:
- [T411] Update `ai-enn-memory-gateway-integration/README.md` to reflect @Tool annotation approach
- [T412] Remove "FunctionCallback Registry" section from README
- [T413] Add "Using @Tool Annotation" section with examples
- [T414] Document how to create new tools (add @Component bean with @Tool method)
- [T415] Add migration notes from FunctionCallbackRegistry to @Tool annotation
- [T416] Update Spring AI version compatibility table in README
- [T417] Remove outdated "AI-Implicit" tool invocation section (now native)

**Outcome**: Documentation reflects current @Tool annotation implementation.

### Phase 32: Integration Testing and Validation

**Purpose**: End-to-end validation of @Tool annotation migration.

**Tasks**:
- [T418] Create integration test: `ToolCallingIntegrationTest.java` in starter module
- [T419] Annotate with `@SpringBootTest` to load full application context
- [T420] Test POST `/v1/chat/tool-calling` with "What's the current time?"
- [T421] Test POST `/v1/chat/tool-calling` with "Calculate 42 * 17"
- [T422] Test POST `/v1/chat/tool-calling` with general knowledge (no tools called)
- [T423] Verify response contains `toolCalls` array with correct metadata
- [T424] Verify tool execution time is tracked (<100ms)
- [T425] Run integration test: `mvn test -pl ai-enn-memory-gateway-starter`

**Outcome**: End-to-end integration validates @Tool annotation tool calling works.

### Phase 33: Cleanup and Polish

**Purpose**: Remove unused code, imports, and polish the migration.

**Tasks**:
- [T426] Remove unused imports from ToolCallingAIService.java
- [T427] Remove unused imports from tool classes
- [T428] Add JavaDoc comments to simplified ToolCallingAIService
- [T429] Add @Tool parameter descriptions to tool methods for better AI context
- [T430] Verify no unused methods in tool classes (remove if any)
- [T431] Run full build: `mvn clean install -DskipTests`
- [T432] Run all tests: `mvn test`
- [T433] Verify all 33 tests (or fewer if removed) pass
- [T434] Check for code style violations: `mvn checkstyle:check` (if configured)
- [T435] Generate test coverage: `mvn jacoco:report` and verify >80% coverage

**Outcome**: Clean, polished @Tool annotation migration.

### Phase 34: Update Feature Documentation

**Purpose**: Update spec.md and tasks.md to reflect @Tool migration completion.

**Tasks**:
- [T436] Update spec.md to remove "AI-Implicit Tool Calling" (now native via @Tool)
- [T437] Add "Spring AI 1.1.2 @Tool Annotation" section to spec.md technical requirements
- [T438] Update `spec.md` architecture compliance section to mention @Tool auto-discovery
- [T439] Update `tasks.md` to mark T369-T435 as completed
- [T440] Add migration summary to `tasks.md` (Phase 26-34)
- [T441] Update Spring AI version in `CLAUDE.md` project instructions

**Outcome**: Feature documentation up-to-date with @Tool annotation migration.

## Data Model (Phase 26-34)

**Unchanged**: All DTOs remain the same (backward compatible).
- `ToolCallingRequest`, `ToolCallingResponse`, `ToolCallResult` existing
- `DateTimeResponse`, `CalculatorRequest`, `CalculatorResponse` existing

## API Contracts (Phase 26-34)

**Unchanged**: All REST APIs remain the same.
- `POST /v1/chat/tool-calling` (existing, no change)
- Request/Response formats identical

## Quickstart Guide for @Tool Annotation (Phase 27)

### Creating a New Tool

1. **Create a @Component bean** in `ai-enn-memory-gateway-integration/src/main/java/com/enn/memory/integration/ai/tool/`:

```java
package com.enn.memory.integration.ai.tool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.model.function.FunctionCallback;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Component
public class WeatherTool {

    /**
     * Get current weather for a location
     *
     * @param location City name or location
     * @return Weather information string
     */
    @FunctionTool("Get current weather for a location")
    public String getCurrentWeather(String location) {
        log.debug("WeatherTool.getCurrentWeather(location={}) called", location);
        // Implementation: call weather API or mock response
        return "Weather in " + location + ": 25°C, Sunny";
    }
}
```

2. **No registration needed**: Spring AI auto-discovers @Tool methods in @Component beans.

3. **Test the tool**:

```java
POST /v1/chat/tool-calling
{
  "question": "What's the weather in Shanghai?"
}
```

Response will include tool execution:
```json
{
  "answer": "The weather in Shanghai is 25°C and sunny.",
  "toolCalls": [
    {
      "toolName": "getCurrentWeather",
      "arguments": "{\"location\":\"Shanghai\"}",
      "result": "Weather in Shanghai: 25°C, Sunny",
      "executionTimeMs": 45
    }
  ]
}
```

### Tool Naming Convention

- **Method Name**: Used as tool name in AI model (e.g., `getCurrentWeather`)
- **@Tool Description**: Tells AI model what the tool does
- **Parameters**: Method parameters are automatically extracted as tool arguments

### Tool Return Type Support

- **String**: Returns simple text response
- **POJO**: Returns structured object (auto-serialized to JSON)
- **void**: No return value (side-effect only, e.g., logging, database write)

## Phase Execution Order & Dependencies

```
[Phase 26] Update Dependencies (BOM versions)
    ↓
[Phase 27] Migrate Tool Classes to @Tool Annotation
    ↓
[Phase 28] Refactor ToolCallingAIService (Simplify)
    ↓
[Phase 29] Remove FunctionCallbackRegistry
    ↓
[Phase 30] Refactor Tests for @Tool Annotation
    ↓
[Phase 31] Update Integration Module Documentation
    ↓
[Phase 32] Integration Testing and Validation
    ↓
[Phase 33] Cleanup and Polish
    ↓
[Phase 34] Update Feature Documentation
```

**Parallel Opportunities**:
- [Phase 31] (Documentation) can run parallel with [Phase 32] (Integration Testing)
- [Phase 33] (Cleanup) tasks T426-T430 can run parallel
- [Phase 34] (Feature Documentation) is independent after Phase 32

**Critical Path**:
- Phase 26 (Dependencies) → Phase 27 (Tools) → Phase 28 (Service) → Phase 30 (Tests) → Phase 32 (Integration)
- All other phases can run parallel or independently

## Risk Assessment & Mitigation

### Low Risk (Acceptable)

| Risk | Impact | Mitigation |
|------|--------|------------|
| @Tool annotation not working as expected | Test failures (Phase 30) | Spring AI 1.1.2 is stable, @Tool is documented feature |
| Tool execution time measurement lost | Performance regression | Re-add timing in handleToolCalls() (Phase 28) |
| Existing tests fail | Regression | Refactor tests for new approach (Phase 30) |

### Medium Risk (Monitor)

| Risk | Impact | Mitigation |
|------|--------|------------|
| AI model not calling tools correctly | User experience | Test with real GPT-4/Claude model (Phase 32) |
| Backward compatibility broken | API changes | DTOs and controllers unchanged, only internal implementation |

### No High Risks Identified

## Success Criteria

**Phase 26 (Dependencies)**:
- [ ] Maven build succeeds with BOM-managed versions
- [ ] No conflicting Spring AI versions in dependency tree

**Phase 27 (Tool Classes)**:
- [ ] All 3 tool classes have @Tool annotations on public methods
- [ ] Tool classes compile without errors
- [ ] No getName()/getDescription() methods remain

**Phase 28 (Service Simplification)**:
- [ ] ToolCallingAIService reduced to ~100 LOC
- [ ] No manual keyword detection code remains
- [ ] ChatModel tool calling works (via integration test)

**Phase 29 (Registry Removal)**:
- [ ] FunctionCallbackRegistry.java deleted
- [ ] FunctionCallbackRegistryTest deleted
- [ ] No registry package references remain

**Phase 30 (Tests)**:
- [ ] Tests pass (target ~5 tests, all green)
- [ ] Test coverage >80% for ToolCallingAIService
- [ ] Integration tests validate end-to-end flow

**Phase 31-34 (Documentation, Integration, Polish)**:
- [ ] README reflects @Tool approach
- [ ] Integration tests validate POST /v1/chat/tool-calling
- [ ] Full project builds: `mvn clean install`
- [ ] Feature documentation updated

**Overall Migration Success**:
- [ ] Code reduced by ~500 LOC (registry + manual detection)
- [ ] Tests reduced from 33 to ~5 (simpler approach)
- [ ] AI-implicit tool invocation works (AI decides which tools to call)
- [ ] Backward compatible (API unchanged)
- [ ] Spring AI 1.1.2 BOM manages all versions

## Migration Summary

**From**: Manual FunctionCallbackRegistry + keyword-based tool detection (Phases 19-25, 74 tasks)
**To**: Native Spring AI 1.1.2 @Tool annotation + ChatModel tool calling (Phases 26-34, 67 tasks)

**Benefits**:
1. **Less Code**: ~500 LOC removed (no custom registry)
2. **Simpler Tests**: 33 tests → ~5 tests (test what matters)
3. **Declarative**: @Tool annotation vs manual registration
4. **AI-Native**: ChatModel decides tool invocation (no keyword parsing)
5. **Maintenance**: No registry code to maintain, auto-discovery by Spring AI

**Backward Compatibility**: Full (APIs and DTOs unchanged)
**Code Quality**: Increased (spring-ai best practices)
**Risk**: Low (stable Spring AI 1.1.2, well-documented @Tool feature)

---

**Implementation Note**: Follow constitution rules (分层架构, 依赖方向, 文档简化). No CLAUDE.md files in subdirectories. Only plan.md generated for migration planning.
