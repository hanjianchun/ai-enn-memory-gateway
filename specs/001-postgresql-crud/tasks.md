---

description: "Task list for Spring AI MCP memory gateway implementation"
---

# Tasks: Spring AI MCP for Memory Gateway

**Input**: Design documents from `/specs/001-postgresql-crud/`
**Prerequisites**: plan.md (required), spec.md (required for user stories)
**Note**: Tests are NOT included in this implementation batch based on specification

**Organization**: Tasks are grouped by implementation layer aligned with constitution principles. All MCP tools use Spring AI @Tool annotations as specified.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1, US2, US3)
- Include exact file paths in descriptions

## Path Conventions

Multi-module Maven project:
- `ai-enn-memory-gateway-[module]/src/main/java/com/enn/memory/[layer]/`

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Project initialization and dependency management for Spring AI MCP

- [ ] T001 Add Spring AI MCP starter to parent pom.xml dependencyManagement in pom.xml
- [ ] T002 [P] Add spring-ai-mcp-server-spring-boot-starter dependency to ai-enn-memory-gateway-integration/pom.xml
- [ ] T003 [P] Ensure postgresql driver dependency in ai-enn-memory-gateway-starter/pom.xml
- [ ] T004 [P] Update CLAUDE.md with Spring AI MCP technology information (already done)

**Checkpoint**: Dependencies configured, ready for foundational setup

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Core infrastructure that MUST be complete before MCP implementation

**⚠️ CRITICAL**: No MCP work can begin until this phase is complete

### Database Setup

- [ ] T005 Create database initialization script in ai-enn-memory-gateway-starter/src/main/resources/db/schema.sql
- [ ] T006 Create index on user_id in ai-enn-memory-gateway-starter/src/main/resources/db/indexes.sql

### Facade Layer (Shared DTOs)

- [ ] T007 [P] Create MemoryRecordDTO with Lombok in ai-enn-memory-gateway-facade/src/main/java/com/enn/memory/facade/dto/MemoryRecordDTO.java

### Configuration

- [ ] T008 [P] Configure MCP server settings in ai-enn-memory-gateway-starter/src/main/resources/application.properties
- [ ] T009 [P] Configure MCP server local overrides in ai-enn-memory-gateway-starter/src/main/resources/application-local.properties
- [ ] T010 [P] Configure datasource in ai-enn-memory-gateway-starter/src/main/resources/application.properties
- [ ] T011 [P] Configure MyBatis mapper locations in ai-enn-memory-gateway-starter/src/main/resources/application.properties

**Checkpoint**: Foundation ready - database schema, DTOs, and configuration complete

---

## Phase 3: User Story 1 - Database Access Layer (Priority: P1) 🎯 MVP

**Goal**: Establish MyBatis-based data access for memory records table

**Independent Test**: Database connection works, MyBatis mapper can execute simple query

### Implementation for User Story 1

- [ ] T012 [P] [US1] Create MemoryRecordPO with Lombok in ai-enn-memory-gateway-dal/src/main/java/com/enn/memory/dal/po/MemoryRecordPO.java
- [ ] T013 [P] [US1] Create MyBatis XML mapper directory in ai-enn-memory-gateway-dal/src/main/resources/com/enn/memory/dal/mapper/
- [ ] T014 [US1] Create MemoryRecordMapper interface in ai-enn-memory-gateway-dal/src/main/java/com/enn/memory/dal/mapper/MemoryRecordMapper.java
- [ ] T015 [US1] Implement insert SQL in ai-enn-memory-gateway-dal/src/main/resources/com/enn/memory/dal/mapper/MemoryRecordMapper.xml
- [ ] T016 [US1] Implement selectById SQL in ai-enn-memory-gateway-dal/src/main/resources/com/enn/memory/dal/mapper/MemoryRecordMapper.xml
- [ ] T017 [US1] Implement update SQL in ai-enn-memory-gateway-dal/src/main/resources/com/enn/memory/dal/mapper/MemoryRecordMapper.xml
- [ ] T018 [US1] Implement deleteById SQL in ai-enn-memory-gateway-dal/src/main/resources/com/enn/memory/dal/mapper/MemoryRecordMapper.xml
- [ ] T019 [US1] Implement listByUserId SQL in ai-enn-memory-gateway-dal/src/main/resources/com/enn/memory/dal/mapper/MemoryRecordMapper.xml

**Checkpoint**: DAL layer complete - can perform all CRUD operations on memory_records table

---

## Phase 4: User Story 2 - Service Layer (Priority: P2)

**Goal**: Business logic layer providing CRUD services with transaction management

**Independent Test**: Service methods can be called and perform database operations

### Implementation for User Story 2

- [ ] T020 [P] [US2] Create MemoryRecordService interface in ai-enn-memory-gateway-core-service/src/main/java/com/enn/memory/core/service/MemoryRecordService.java
- [ ] T021 [US2] Create MemoryRecordServiceImpl in ai-enn-memory-gateway-core-service/src/main/java/com/enn/memory/core/service/impl/MemoryRecordServiceImpl.java
- [ ] T022 [US2] Implement create method in MemoryRecordServiceImpl.java (depends on T020, T021)
- [ ] T023 [US2] Implement getById method in MemoryRecordServiceImpl.java
- [ ] T024 [US2] Implement update method in MemoryRecordServiceImpl.java
- [ ] T025 [US2] Implement deleteById method in MemoryRecordServiceImpl.java
- [ ] T026 [US2] Implement list method with filtering and pagination in MemoryRecordServiceImpl.java
- [ ] T027 [US2] Add @Transactional annotations to write operations in MemoryRecordServiceImpl.java
- [ ] T028 [US2] Add PO to DTO conversions in MemoryRecordServiceImpl.java

**Checkpoint**: Service layer complete - business logic handles all CRUD operations

---

## Phase 5: User Story 3 - MCP Tools Implementation (Priority: P3)

**Goal**: Expose CRUD operations as MCP tools using Spring AI @Tool annotations

**Independent Test**: MCP server starts, tools are discoverable, tools can be called via MCP client

### Implementation for User Story 3

#### MCP Configuration

- [ ] T029 [P] [US3] Create McpServerConfig in ai-enn-memory-gateway-integration/src/main/java/com/enn/memory/integration/mcp/config/McpServerConfig.java

#### MCP Tool Implementation (with @Tool annotations)

- [ ] T030 [P] [US3] Create tool package directory in ai-enn-memory-gateway-integration/src/main/java/com/enn/memory/integration/mcp/tool/
- [ ] T031 [US3] Implement CreateMemoryTool with @Tool annotation in ai-enn-memory-gateway-integration/src/main/java/com/enn/memory/integration/mcp/tool/CreateMemoryTool.java
- [ ] T032 [US3] Add @ToolParam annotations in CreateMemoryTool.java for content and userId parameters
- [ ] T033 [US3] Implement GetMemoryTool with @Tool annotation in ai-enn-memory-gateway-integration/src/main/java/com/enn/memory/integration/mcp/tool/GetMemoryTool.java
- [ ] T034 [US3] Add @ToolParam annotation in GetMemoryTool.java for id parameter
- [ ] T035 [US3] Implement UpdateMemoryTool with @Tool annotation in ai-enn-memory-gateway-integration/src/main/java/com/enn/memory/integration/mcp/tool/UpdateMemoryTool.java
- [ ] T036 [US3] Add @ToolParam annotations in UpdateMemoryTool.java for id and content parameters
- [ ] T037 [US3] Implement DeleteMemoryTool with @Tool annotation in ai-enn-memory-gateway-integration/src/main/java/com/enn/memory/integration/mcp/tool/DeleteMemoryTool.java
- [ ] T038 [US3] Add @ToolParam annotation in DeleteMemoryTool.java for id parameter
- [ ] T039 [US3] Implement ListMemoriesTool with @Tool annotation in ai-enn-memory-gateway-integration/src/main/java/com/enn/memory/integration/mcp/tool/ListMemoriesTool.java
- [ ] T040 [US3] Add @ToolParam annotations in ListMemoriesTool.java for userId, limit, offset parameters
- [ ] T041 [US3] Inject MemoryRecordService in all MCP tool classes (depends on T021)
- [ ] T042 [US3] Add proper error handling descriptions in @Tool annotations

#### Integration Tool Controller (optional - for tool listing)

- [ ] T043 [P] [US3] Create MemoryRecordToolRegistry in ai-enn-memory-gateway-integration/src/main/java/com/enn/memory/integration/mcp/tool/MemoryRecordToolRegistry.java

**Checkpoint**: MCP tools complete - all 5 tools use @Tool annotations, accessible via MCP protocol

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Final integration and improvements

- [ ] T044 [P] Verify all @Tool annotation parameter descriptions are clear
- [ ] T045 [P] Add logging to MCP tool methods
- [ ] T046 [P] Update plan.md with actual file paths if any deviations occurred
- [ ] T047 Verify MCP server can be started and tools are discoverable
- [ ] T048 Run quickstart.md validation - build project successfully
- [ ] T049 Verify database connection and schema creation on startup

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies - can start immediately
- **Foundational (Phase 2)**: Depends on Setup completion (T001-T004) - BLOCKS all user stories
- **User Story 1 (DAL)**: Depends on Foundational (T005-T011)
- **User Story 2 (Service)**: Depends on User Story 1 completion (T012-T019)
- **User Story 3 (MCP Tools)**: Depends on User Story 2 completion (T020-T028)
- **Polish (Phase 6)**: Depends on User Story 3 completion

### User Story Dependencies

- **User Story 1 (DAL - P1)**: T012-T019 - Foundation for all CRUD operations
- **User Story 2 (Service - P2)**: T020-T028 - Business logic calling DAL
- **User Story 3 (MCP Tools - P3)**: T029-T043 - MCP layer using @Tool annotations calling Service

### Within Each User Story

- PO/DTO creation marked [P] can run in parallel
- Mapper implementations can write SQLs in parallel (different SQLs, same XML)
- Service methods can be implemented in parallel after interface is created
- MCP tools can be implemented in parallel (different classes)

### Parallel Opportunities

- **Setup Phase**: T002, T003, T004 can run in parallel
- **Foundational Phase**: T007, T008, T009, T010, T011 can run in parallel
- **User Story 1**: T012 can run in parallel with T013
- **User Story 2**: T022-T026 can run in parallel after T020-T021
- **User Story 3**: T031, T033, T035, T037, T039 can run in parallel after T041
- **User Story 3**: T043 can run in parallel with tool implementations
- **Polish Phase**: T044, T045, T046 can run in parallel

---

## Parallel Example: User Story 3 (MCP Tools)

```bash
# After T029 and T041 complete, launch all 5 MCP tool implementations in parallel:
Task: "Implement CreateMemoryTool with @Tool annotation in..."
Task: "Implement GetMemoryTool with @Tool annotation in..."
Task: "Implement UpdateMemoryTool with @Tool annotation in..."
Task: "Implement DeleteMemoryTool with @Tool annotation in..."
Task: "Implement ListMemoriesTool with @Tool annotation in..."
```

---

## Implementation Strategy

### Incremental Delivery

1. **Phase 1 (Setup)**: Configure dependencies
2. **Phase 2 (Foundational)**: Database schema, DTOs, configuration
3. **Phase 3 (US1 - DAL)**: MyBatis mapping - can independently test database access
4. **Phase 4 (US2 - Service)**: Business logic - can independently test service methods
5. **Phase 5 (US3 - MCP Tools)**: MCP protocol layer with @Tool annotations - full feature complete
6. **Phase 6 (Polish)**: Final validation

### Key Implementation Notes

**MCP Tool Annotations**:
- Use `@Tool(description = "...")` on each tool method
- Use `@ToolParam(description = "...")` on each method parameter
- Tool methods must be in @Component or @Service classes
- Return types must be serializable (DTOs, Maps, or primitives)

**Layer Compliance**:
- DAL (ai-enn-memory-gateway-dal) → MyBatis PO and Mapper only
- Service (ai-enn-memory-gateway-core-service) → Business logic calling DAL
- Integration (ai-enn-memory-gateway-integration) → MCP tools using @Tool annotations calling Service
- Facade (ai-enn-memory-gateway-facade) → Shared DTOs

**Lombok Usage**:
- All PO/DTO classes must use: @Data, @NoArgsConstructor, @AllArgsConstructor, @Builder

---

## Task Summary

- **Total Tasks**: 49
- **Setup Phase**: 4 tasks
- **Foundational Phase**: 7 tasks
- **User Story 1 (DAL)**: 8 tasks
- **User Story 2 (Service)**: 9 tasks
- **User Story 3 (MCP Tools)**: 15 tasks
- **Polish Phase**: 6 tasks

**Parallel Tasks**: 17 tasks marked [P] (35% parallelization opportunity)
**Sequential Critical Path**: 32 tasks (65%)

---

## MVP Scope

**Recommended MVP**: Complete Phases 1-3 (Setup + Foundational + US1 - DAL)

This provides:
- Working database schema
- All MyBatis CRUD operations
- Ability to verify data access layer independently

**Full Feature MVP**: Complete All Phases 1-6

This delivers:
- End-to-end MCP server
- All 5 MCP tools with @Tool annotations
- Complete CRUD functionality via MCP protocol
