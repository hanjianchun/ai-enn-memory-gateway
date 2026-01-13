# AI ENN Memory Gateway - 项目结构说明

## 📋 项目概述

| 项目信息 | 详情 |
|---------|------|
| **项目名称** | ai-enn-memory-gateway |
| **版本** | 1.0.0 |
| **Java 版本** | 17 |
| **构建工具** | Maven |
| **基础框架** | Spring Boot 3.2.5 |
| **包结构** | com.enn.memory.* |

---

## 🏗️ 整体架构

```
ai-enn-memory-gateway/
├── ai-enn-memory-gateway-web          # Web 层 - API 接口
├── ai-enn-memory-gateway-common       # 公共模块 - 工具类和常量
├── ai-enn-memory-gateway-dal          # 数据访问层 - DAO/PO/Mapper
├── ai-enn-memory-gateway-integration  # 集成层 - 外部系统集成
├── ai-enn-memory-gateway-processor    # 处理器模块 - 业务逻辑处理
├── ai-enn-memory-gateway-facade       # 门面层 - 接口定义和 DTO
├── ai-enn-memory-gateway-starter      # 启动模块 - 应用入口和配置
├── ai-enn-memory-gateway-service      # 服务层 - 核心和业务服务
│   ├── ai-enn-memory-gateway-core-service    # 核心服务
│   └── ai-enn-memory-gateway-biz-service    # 业务服务
└── ai-enn-memory-gateway-client       # 客户端模块 - 外部调用 SDK
```

---

## 📦 模块详解

### 1. ai-enn-memory-gateway-web

**职责**：提供 HTTP RESTful API 接口

**依赖关系**：
- 依赖：`ai-enn-memory-gateway-core-service`
- 框架：`spring-boot-starter-web`

**包结构**：
```
com.enn.memory.web/
└── controller/         # 控制器
    ├── ConfigserviceDemoController.java
    └── WebCrossConfig.java
```

**关键文件**：
- `pom.xml`: Web 模块配置

---

### 2. ai-enn-memory-gateway-common

**职责**：公共工具类、常量、枚举、异常定义

**依赖关系**：
- 无项目内部依赖
- 可被所有其他模块依赖

**包结构**：
```
com.enn.memory.common/
```

---

### 3. ai-enn-memory-gateway-dal

**职责**：数据访问层，处理数据库操作

**依赖关系**：
- 依赖：`ai-enn-memory-gateway-common`
- 持久化：MyBatis

**包结构**：
```
com.enn.memory.dal/
├── mapper/         # MyBatis Mapper 接口
├── po/            # 持久化对象
└── resources/
    └── com/enn/memory/dal/mapper/  # MyBatis XML 映射文件
```

**技术栈**：
- MyBatis
- PostgreSQL (从 specs/002-postgresql-crud 可知)

---

### 4. ai-enn-memory-gateway-integration

**职责**：外部系统集成，如第三方服务调用、消息队列等

**依赖关系**：
- 依赖：`ai-enn-memory-gateway-common`
- 可依赖：`ai-enn-memory-gateway-facade`

**包结构**：
```
com.enn.memory.integration/
```

---

### 5. ai-enn-memory-gateway-processor

**职责**：业务逻辑处理器，处理复杂业务流程

**依赖关系**：
- 依赖：`ai-enn-memory-gateway-facade`
- 依赖：`ai-enn-memory-gateway-service`
- 依赖：`ai-enn-memory-gateway-dal`

**包结构**：
```
com.enn.memory.processor/
```

---

### 6. ai-enn-memory-gateway-facade

**职责**：门面层，定义接口契约、DTO、VO 等

**依赖关系**：
- 依赖：`ai-enn-memory-gateway-common`
- 被其他模块依赖（最底层）

**包结构**：
```
com.enn.memory.facade/
```

---

### 7. ai-enn-memory-gateway-starter

**职责**：应用启动模块，包含应用入口和核心配置

**依赖关系**：
- 依赖：所有业务模块
- 框架：Spring Boot

**关键文件**：
- `ApplicationRunner.java`: 应用启动入口
- `application.properties`: 应用配置
- `application-local.properties`: 本地环境配置
- `application-cloud.properties`: 云环境配置
- `log4j2.xml`: 日志配置

**包结构**：
```
com.enn.memory.starter/
└── run/
    ├── ApplicationRunner.java
    └── test/                        # 测试相关
        ├── IntegrationTestWebController.java
        └── TestApplicationRunner.java
```

**配置文件**：
```
resources/
├── application.properties           # 主配置
├── application-local.properties     # 本地配置
├── application-cloud.properties     # 云配置
└── log4j2.xml                       # 日志配置
```

---

### 8. ai-enn-memory-gateway-service

服务层模块，分为两个子模块：

#### 8.1 ai-enn-memory-gateway-core-service

**职责**：核心服务，提供基础能力服务

**依赖关系**：
- 依赖：`ai-enn-memory-gateway-dal`
- 依赖：`ai-enn-memory-gateway-facade`

**包结构**：
```
com.enn.memory.core.service/
└── impl/
    └── CheckLoggerLevelService.java
```

---

#### 8.2 ai-enn-memory-gateway-biz-service

**职责**：业务服务，实现具体业务逻辑

**依赖关系**：
- 依赖：`ai-enn-memory-gateway-core-service`
- 依赖：`ai-enn-memory-gateway-integration`
- 依赖：`ai-enn-memory-gateway-facade`

**包结构**：
```
com.enn.memory.biz.service/
```

---

### 9. ai-enn-memory-gateway-client

**职责**：客户端 SDK，供外部系统调用本服务

**依赖关系**：
- 依赖：`ai-enn-memory-gateway-facade`

**包结构**：
```
com.enn.memory.client/
```

---

## 🔧 配置和规范目录

### .specify 目录 - 项目规范系统

**职责**：管理项目开发规范、模板和自动化脚本

```
.specify/
├── memory/
│   └── constitution.md                 # 项目宪法：核心原则和规范
├── templates/
│   ├── spec-template.md               # 需求规格文档模板
│   ├── plan-template.md               # 实施计划模板
│   ├── tasks-template.md              # 任务清单模板
│   └── checklist-template.md          # 检查清单模板
└── scripts/
    └── bash/
        ├── create-new-feature.sh      # 创建新功能分支
        ├── setup-plan.sh              # 初始化计划文档
        ├── update-agent-context.sh    # 更新 AI 助手上下文
        └── check-prerequisites.sh    # 检查开发环境
```

## 🔗 模块依赖关系图

```
┌─────────────────────────────────────────────────────────────┐
│                    ai-enn-memory-gateway-starter             │
│                        (应用启动层)                            │
└──────────────────────┬──────────────────────────────────────┘
                       │
        ┌──────────────┼──────────────┐
        │              │              │
        ▼              ▼              ▼
┌──────────────┐ ┌──────────┐ ┌──────────────────┐
│      web     │ │processor │ │   service         │
│  (API 层)    │ │(处理层)   │ │   (服务层)        │
└──────────────┘ └──────────┘ └──────────────────┘
        │              │              │
        │              │       ┌──────┴──────┐
        │              │       │             │
        │              │       ▼             ▼
        │              │ ┌──────────┐ ┌──────────┐
        │              │ │  core    │ │   biz    │
        │              │ │ service  │ │ service  │
        │              │ └──────────┘ └──────────┘
        │              │       │             │
        │              └───────┼─────────────┘
        ▼                      ▼
┌──────────────┐      ┌──────────────┐
│    facade    │◄────►│  integration │
│   (门面层)   │      │   (集成层)   │
└──────────────┘      └──────────────┘
        │
        ▼
┌──────────────┐      ┌──────────────┐
│     dal      │      │   common     │
│  (数据层)    │      │   (公共层)   │
└──────────────┘      └──────────────┘
        │
        ▼
   ┌─────────┐
   │  Client │
   │ (SDK层) │
   └─────────┘
```
