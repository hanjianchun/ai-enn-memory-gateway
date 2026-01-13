# Feature Specification: MyBatis-Plus Integration

**Feature Branch**: `001-postgresql-crud`
**Created**: 2026-01-08
**Status**: Draft
**Input**: 引入 MyBatis-Plus 简化 Mapper 和 Service 代码

## User Scenarios & Testing (mandatory)

### User Story 1 - MyBatis-Plus 依赖引入 (Priority: P1)

配置 MyBatis-Plus 依赖，替换原有的 MyBatis 基础配置，建立 MyBatis-Plus 基础框架。

**Why this priority**: MyBatis-Plus 提供了开箱即用的通用 Mapper 和 Service，能大幅减少样板代码，必须首先引入。

**Independent Test**: 引入依赖后应用能够正常启动，MyBatis-Plus 扫描器能够正确扫描 Mapper。

**Acceptance Scenarios**:

1. **Given** MyBatis-Plus 依赖已配置， **When** 应用启动， **Then** MyBatis-Plus 自动配置生效
2. **Given** MyBatis-Plus 扫描器已配置， **When** 扫描 Mapper， **Then** 能够正确识别并注入 Mapper Bean

---

### User Story 2 - Mapper 层简化 (Priority: P2)

使用 MyBatis-Plus 的 BaseMapper 替换自定义 Mapper 接口，自动生成基础 CRUD 方法。

**Why this priority**: Mapper 层是最底层的数据访问层，简化后能最大幅度减少代码量。

**Independent Test**: 使用 BaseMapper 的通用方法能够正常执行数据库操作。

**Acceptance Scenarios**:

1. **Given** Mapper 继承 BaseMapper， **When** 进行增删改查操作， **Then** 无需编写 SQL 即可正常执行
2. **Given** 特殊查询需求， **When** 自定义 SQL 方法， **Then** 能够与 MyBatis-Plus 方法共存

---

### User Story 3 - Service 层简化 (Priority: P3)

使用 MyBatis-Plus 的 Service 和 ServiceImpl 替换自定义 Service，自动获取 CRUD 方法。

**Why this priority**: Service 层是业务逻辑层，使用 MyBatis-Plus Service 能减少通用的 CRUD 代码，让开发者专注于业务逻辑。

**Independent Test**: Service 层能够使用继承的方法进行数据库操作。

**Acceptance Scenarios**:

1. **Given** Service 继承 IService， **When** 调用基础方法， **Then** 无需编写具体实现即可执行
2. **Given** 特殊业务逻辑， **When** 自定义方法， **Then** 能够继承 MyBatis-Plus 的基础实现

---

## Requirements (mandatory)

### Functional Requirements

- **FR-001**: 引入 MyBatis-Plus 依赖，配置 Maven
- **FR-002**: 更新父 pom.xml 的 dependencyManagement 管理 MyBatis-Plus 版本
- **FR-003**: 更新 DAL 模块 pom.xml，替换 MyBatis 依赖为 MyBatis-Plus
- **FR-004**: 配置 MyBatis-Plus 的 Mapper 扫描包路径
- **FR-005**: 将 MemoryRecordMapper 改为继承 BaseMapper<MemoryRecordPO>
- **FR-006**: 删除 MemoryRecordMapper.xml 中的基础 CRUD SQL
- **FR-007**: 在 MemoryRecordServiceImpl 中继承 Service<MemoryRecordPO>
- **FR-008**: 删除 Service 中通用的 CRUD 方法实现
- **FR-009**: 在 PO 类中添加 MyBatis-Plus 注解（@TableName, @TableId, @TableField）
- **FR-010**: 保留自定义的业务逻辑方法和复杂查询

### Key Entities

- **MemoryRecord**: 现有示例实体
  - 继承 BaseMapper
  - 使用 @TableName 注解指定表名
  - 使用 @TableId 注解标识主键
  - 使用 @TableField 注解映射字段

## Success Criteria (mandatory)

### Measurable Outcomes

- **SC-001**: MyBatis-Plus 依赖成功引入，应用正常启动
- **SC-002**: Mapper 层代码量减少，基础 CRUD 无需编写
- **SC-003**: Service 层代码量减少，基础 CRUD 无需编写
- **SC-004**: 现有功能保持不变，API 接口正常工作
- **SC-005**: 遵循项目技术规范和依赖方向原则

## Architecture Compliance (mandatory)

- MyBatis-Plus 仅用于 DAL 层，不改变模块依赖方向
- 遵循项目分层架构和模块边界原则
- Common 层不引入 MyBatis-Plus 依赖
