# Java 服务开发操作手册

从脚手架生成 Java 服务，配置本地运行环境，再用 Codex 或 Claude Code 完成首个 Story。

## 目录

- [生成项目](#生成项目)
- [启动服务](#启动服务)
- [开发第一个 Story](#开发第一个-story)
- [验证与发布](#验证与发布)
- [维护项目规范](#维护项目规范)

## 生成项目

准备 Python 3.10+、Git、tar、Java 17 和 Maven。使用 `java -version` 和 `mvn -version` 确认 Maven 运行在 Java 17 环境。

在脚手架仓库根目录执行：

```bash
python3 scripts/new_spring_boot.py task-service \
  --group com.example \
  --output ../task-service
cd ../task-service
mvn test
```

`task-service` 是 Maven Artifact ID，`com.example` 是 Group ID。目标目录需要尚未创建。输出目录包含独立 Git 仓库、`pom.xml`、Spring Boot 启动类、任务创建和查询示例、Mapper XML、建表脚本、接口测试、项目规范和两套代理技能。Spring Boot 默认为 3.5.x，可通过 `--boot-version` 指定该系列的补丁版本。

使用团队 Maven 配置时，在生成项目根目录为每条 Maven 命令加上 `-s`：

```bash
maven_settings="/absolute/path/to/settings.xml"
mvn -s "$maven_settings" test
```

## 启动服务

默认运行环境使用 MySQL 和 ZooKeeper。生成的应用配置在 `src/main/resources/application.yml` 和 `application-local.yml`，测试配置在 `src/test/resources/application-test.yml`。

运行任务接口前，在示例数据库执行 `src/main/resources/db/schema/task.sql`。任务 SQL 保存在
`src/main/resources/mapper/task/TaskMapper.xml`，文件内记录每条语句的用途、参数和结果。

### 默认模式：ZooKeeper 配置中心

设置 `ZOOKEEPER_CONNECT_STRING`，使用 ZooKeeper 的 `host:port`。默认地址是 `127.0.0.1:2181`。共享属性放在 `/config/application`，服务专属属性放在 `/config/<应用名>`。例如，`task-service` 的数据源 URL 可以通过节点 `/config/task-service/spring.datasource.url` 提供。数据库凭据由运行环境注入。

```bash
export ZOOKEEPER_CONNECT_STRING='127.0.0.1:2181'
mvn spring-boot:run
```

### 本地模式：直连 MySQL

在本机创建数据库和有访问权限的应用账号，在启动终端设置以下环境变量。把示例数据库名和用户名替换为实际值，并通过本地环境提供 `DB_PASSWORD`。

```bash
export SPRING_PROFILES_ACTIVE=local
export DB_URL='jdbc:mysql://127.0.0.1:3306/task_service'
export DB_USERNAME='app_user'
mvn spring-boot:run
```

在另一个终端执行 `curl -fsS http://localhost:8080/actuator/health`。健康时返回 `{"status":"UP"}`。如果端口被占用，可以设置 `SERVER_PORT=8081` 后重启，并用对应端口验证。若启动失败，先检查当前 profile、ZooKeeper 地址或 MySQL 连接参数。

## 开发第一个 Story

在桌面端打开生成项目的根目录，或从根目录执行 `codex`。项目的 `AGENTS.md` 提供团队规范、DDD 分层和 Maven 命令。Codex 从 `.agents/skills` 发现技能，Claude Code 从 `.claude/skills` 使用对应工作流。

| 阶段 | Codex 技能 | 交付内容 |
| --- | --- | --- |
| 设计 | `$arch` | 在 `docs/design/` 写明业务用语、操作边界、数据模型和接口契约 |
| 拆分 | `$pm` | 在 `docs/scrum/story/` 写下一条可独立验收的 Story |
| 实现 | `$dev` | 在 `src/main/java/` 交付业务代码，在 `src/test/java/` 加入验证 |
| 验证 | `$qa` | 按 Story 验收标准报告测试结果和剩余风险 |

首个任务可以这样描述：

> 请读取项目的 `AGENTS.md`。参考任务的创建和查询，用 `$arch` 定义「完成任务」用例及合法的状态变化。用 `$pm` 把用例拆成一条可独立验收的 Story。

先按业务能力划分模块，再按层和文件职责分包。用例编排放在 `application/service`，
聚合根和值对象放在 `domain/model` 对应子包，表行实体放在
`infrastructure/persistence/entity`。HTTP DTO 和模型转换器各有自己的包。
用普通 Java 类型表达领域规则，通过 JUnit 验证关键状态变化。

## 验证与发布

- **单元测试**用 JUnit 验证领域规则和应用层行为。
- **接口测试**用 MockMvc 验证 HTTP 状态码、响应结构和输入校验。脚手架自带任务接口和健康端点测试，使用 H2 和 `test` profile，便于本地运行。
- **集成测试**使用隔离的 MySQL 和 ZooKeeper 环境验证数据库语义、配置导入和真实连接。运行前确认目标实例和账号。
- **验收测试**按 Story 验收标准验证完整业务流程，记录结果和版本。

在项目根目录运行 `mvn test`，完整验证运行 `mvn verify`，打包运行 `mvn package`。默认构建运行生成的冒烟测试。增加集成测试后，在项目 POM 配置对应 Maven 目标或 profile。

评审时对照设计、Story、代码和测试逐项确认。配置好实际托管平台后，再使用提交和发布技能。发布前确认构建产物、环境配置、健康检查和回滚版本。发布成功后，使用项目自己的监控和巡检配置验证服务。

## 维护项目规范

脚手架在生成时将团队通用规范和 Java 服务规范合成项目根目录的 `AGENTS.md`。需要新增共享规则时，更新脚手架下的 `templates/common/AGENTS.md` 或 `templates/spring_boot/AGENTS.md`。已生成项目通过审查差异后单独同步，保留自己的业务边界和例外约定。

设计、Story 拆分、测试分层和团队协作的详细背景见 [AI-Native 开发方法论](docs/guides/ai_native_development_guide_book.md)。
