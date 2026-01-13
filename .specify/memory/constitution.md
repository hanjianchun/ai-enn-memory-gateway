<!--
同步影响报告:
版本变更: 1.3.0 → 1.4.0
修改的原则: 无
新增的章节: 无
新增原则: 文件组织原则 - CLAUDE.md 文件创建限制
移除的章节: 无
模板需要更新:
  ✅ plan-template.md - 无特定的 constitution gates，兼容
  ✅ spec-template.md - 无特定的 constitution 约束，兼容
  ✅ tasks-template.md - 无基于原则的任务类型，兼容
后续待办事项: 无
-->

# AI ENN Memory Gateway 项目技术规范

## 核心原则

### 一、分层架构 (不可违背)

所有代码必须遵循预定义的分层架构，严格遵守依赖方向:

- **Web 层** (ai-enn-memory-gateway-web): 仅负责 HTTP RESTful API 接口
- **Service 层** (ai-enn-memory-gateway-service): 核心和业务逻辑处理
- **Processor 层** (ai-enn-memory-gateway-processor): 复杂工作流编排
- **Data Access 层** (ai-enn-memory-gateway-dal): 通过 MyBatis 进行数据库操作
- **Integration 层** (ai-enn-memory-gateway-integration): 外部系统集成
- **Facade 层** (ai-enn-memory-gateway-facade): 接口契约、DTO、VO
- **Common 层** (ai-enn-memory-gateway-common): 共享工具类、常量、异常

**设计理由**: 清晰的关注点分离 (Separation of Concerns) 提高可维护性、可测试性和并行开发能力。违反此原则会产生紧耦合，使代码难以演进。

### 二、依赖方向 (不可违背)

模块依赖必须单向流动 - 从上到下:

```
web → service → facade/common
processor → service → facade/common/dal
integration → facade/common
dal → common
client → facade
```

**设计理由**: 单向依赖防止循环依赖，实现模块独立演进，提高代码库的可预测性。

### 三、模块边界

每个模块必须有单一、明确的职责:

- **web**: 暴露 HTTP 接口、请求验证、响应格式化
- **core-service**: 跨业务逻辑的基础服务
- **biz-service**: 特定领域的业务逻辑实现
- **processor**: 多步骤工作流编排和状态管理
- **dal**: 数据库持久化、PO/Mapper 定义、SQL 查询
- **integration**: 第三方服务调用、消息队列操作
- **facade**: 接口定义、DTO、VO 契约 (最底层，所有模块共享)
- **common**: 工具类、常量、枚举、异常 (所有模块共享)
- **client**: 供消费者使用的外部 SDK
- **starter**: 应用启动代码、配置管理

**设计理由**: 单一职责原则防止模块膨胀，支持独立测试，明确所有权。

### 四、技术标准

所有代码必须遵循强制的技术栈:

- **Java 版本**: 17 (严格要求，不允许其他版本)
- **构建工具**: Maven
- **框架**: Spring Boot 3.2.5
- **ORM**: MyBatis
- **数据库**: PostgreSQL
- **包根**: com.enn.memory.*

**设计理由**: 一致的技术栈确保团队效率、简化 CI/CD、降低各模块的认知负担。

### 五、包结构

所有 Java 源文件必须遵循与模块匹配的包约定:

- Web: `com.enn.memory.web.controller/`
- Core Service: `com.enn.memory.core.service/`
- Biz Service: `com.enn.memory.biz.service/`
- Processor: `com.enn.memory.processor/`
- DAL: `com.enn.memory.dal.mapper/`, `com.enn.memory.dal.po/`, `com.enn.memory.dal.resources/`
- Integration: `com.enn.memory.integration/`
- Facade: `com.enn.memory.facade/`
- Common: `com.enn.memory.common/`
- Starter: `com.enn.memory.starter.run/`
- Client: `com.enn.memory.client/`

**设计理由**: 一致的包结构便于快速代码导航，遵循 Java 约定。

### 六、代码规范

所有实体类（PO、DTO、Request、Response 等）必须使用 Lombok 注解简化代码:

- **实体类必选注解**:
  - `@Data`: 自动生成 getter/setter/toString/equals/hashCode
  - `@Builder`: 支持构建器模式（可选，视场景使用）
  - `@NoArgsConstructor`: 无参构造函数
  - `@AllArgsConstructor`: 全参构造函数（可选，视场景使用）

- **Lombok 依赖配置**:
  ```xml
  <dependency>
      <groupId>org.projectlombok</groupId>
      <artifactId>lombok</artifactId>
      <optional>true</optional>
  </dependency>
  ```

- **Maven 配置要求**:
  - 在父 pom.xml 的 dependencyManagement 中管理 Lombok 版本
  - 各模块 Lombok 依赖设置 `<optional>true</optional>`

**设计理由**: 减少样板代码（boilerplate code），提高代码可读性和维护效率；Lombok 是 Java 生态广泛使用的事实标准工具。

**示例**:
```java
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SamplePO {
    private Long id;
    private String name;
    private LocalDateTime createTime;
}
```

### 七、文件组织

代码辅助文件（如 CLAUDE.md）的创建必须遵循以下限制:

- **允许的位置**:
  - 各模块根目录: 仅允许在 `ai-enn-memory-gateway-xxx/` 模块根目录创建 CLAUDE.md
  - 示例: `/ai-enn-memory-gateway-web/CLAUDE.md`, `/ai-enn-memory-gateway-integration/CLAUDE.md`

- **禁止的位置**:
  - 所有子目录，包括:
    - Java 包目录: 如 `src/main/java/.../CLAUDE.md`
    - 资源目录: 如 `src/main/resources/CLAUDE.md`
    - 测试目录: 如 `src/test/java/.../CLAUDE.md`
    - 其他任何嵌套子目录

**设计理由**: 防止代码库中产生过多的元数据文件，保持代码目录结构清晰；模块级别的文档足以说明模块职责，文件级别的文档会导致代码库膨胀和维护负担；符合文档简化原则。

## 配置管理

### 环境配置

所有配置必须至少支持以下环境:

- **application.properties**: 所有环境共享的基础配置
- **application-local.properties**: 本地开发环境覆盖配置
- **application-cloud.properties**: 生产环境/云环境覆盖配置

配置键必须按逻辑分组并编写文档。

### 日志配置

所有日志必须使用 `log4j2.xml` 配置。日志级别必须恰当:
- ERROR: 需要调查的应用错误
- WARN: 意外但可恢复的条件
- INFO: 重要的业务事件
- DEBUG: 详细的诊断信息 (仅本地)

**设计理由**: 环境特定配置防止意外生产变更，结构化日志支持调试。

## 文档管理

### 文档简化原则 (不可违背)

所有开发指令（如 /speckit.plan、/speckit.tasks）必须只生成单个主文档，避免创建过多文件:

- **/speckit.plan**: 仅生成 `plan.md` 一个文档，所有研究、设计、契约内容整合到该文档中
- **/speckit.tasks**: 仅生成 `tasks.md` 一个文档
- **/speckit.specify**: 仅生成 `spec.md` 一个文档
- 避免创建独立的研究文档、数据模型文档、契约文件等
- 如确需要分离，使用文档内的二级标题 (##) 组织内容

**设计理由**: 减少文件数量，简化版本控制，降低认知负担；单个文档更易于查阅、维护和同步。

## 开发工作流

### 代码组织

实现新功能时:

1. 根据分层架构原则确定合适的模块
2. 如果跨越模块边界，验证依赖方向合规性
3. 如果需要新的 DTO/VO，放在 facade 层 (共享)
4. 如果需要工具类，放在 common 层
5. 如果需要数据库访问，使用 dal 层和 MyBatis
6. 如果需要外部调用，使用 integration 层

### 新增模块

只有在满足以下条件时才允许新增模块:

1. 有明确理由说明当前 10 个模块不足
2. 新模块能融入分层架构
3. 能维持依赖方向原则
4. 获得架构师/技术负责人的批准

**设计理由**: 防止模块泛滥和架构漂移。

## 治理

### 规范合规

本规范优于所有其他实践和约定。本文档与非正式实践之间的任何冲突必须以本规范为准。

### 修订流程

对本规范的修订必须包含以下文档:

1. 清晰的变更理由
2. 对所有模块的影响分析
3. 受影响代码的迁移计划
4. 使用语义化版本进行版本升级:
   - MAJOR: 架构原则变更、模块移除/重构
   - MINOR: 新增原则、现有原则实质性扩展
   - PATCH: 澄清、拼写修正、非语义优化

### 合规审查

所有代码审查必须验证:

1. 模块放置符合分层架构原则
2. 依赖方向遵循单向流动
3. 包结构遵循模块约定
4. 满足技术栈标准
5. 配置遵循环境约定
6. 文件组织符合 CLAUDE.md 创建限制原则

### 运行时指导

功能开发期间的具体实现指导，请参考:
- PROJECT_STRUCTURE.md: 详细的模块职责和包布局
- 模块特定文档: 各模块的 README.md 文件

**版本**: 1.4.0 | **制定日期**: 2026-01-08 | **最后修订**: 2026-01-12
