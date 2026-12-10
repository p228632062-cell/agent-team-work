# Java 服务开发操作手册

从脚手架生成 Java 服务，配置本地运行环境，再用 Codex 或 Claude Code 完成首个 Story。

## 目录

- [生成项目](#生成项目)
- [启动服务](#启动服务)
- [AI 团队角色与调用](#ai-团队角色与调用)
- [设计与 Story](#设计与-story)
- [开发第一个 Story](#开发第一个-story)
- [QA 分层验证与追溯](#qa-分层验证与追溯)
- [一致性检查与代码评审](#一致性检查与代码评审)
- [发布、回滚与巡检](#发布回滚与巡检)
- [使用故障排查](#使用故障排查)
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

## AI 团队角色与调用

在 Codex 桌面端打开生成项目的根目录，或从根目录执行 `codex`。Codex 从 `.agents/skills` 发现技能，CLI 输入 `/skills` 查看列表。在会话里用 `$技能名` 指定工作流。在 Claude Code 中，从项目根目录执行 `claude`，使用 `.claude/skills` 中的同名技能，例如 `/arch`。两端都以新项目的 `AGENTS.md`、`pom.xml` 和实际环境配置为准。

| 角色 | Codex / Claude Code | 何时使用 | 交付内容 |
| --- | --- | --- | --- |
| 架构师 | `$arch` / `/arch` | 定义新能力、领域边界、接口或技术变更 | 概要设计、设计变更论证 |
| 项目经理 | `$pm` / `/pm` | 拆分需求、排期、跟踪状态 | Epic、Story、详细设计、验收标准和看板 |
| 开发者 | `$dev` / `/dev` | 实现已明确的 Story 或修复 | 实现代码、单元与接口测试、本地验证结果 |
| 质量工程师 | `$qa` / `/qa` | 制订测试方案、验证验收标准 | 分层用例、测试报告、失败项及风险 |
| 一致性审查 | `$spec-xchecker` / `/spec-xchecker` | 实现完成、提审或设计变更后 | Design ↔ Scrum ↔ Code ↔ Tests 对齐结果 |
| 提交与提审 | `$commit` / `/commit` | 检查待提交范围、拟定提交或 PR/MR | 语义化提交信息、验证记录及提审说明 |
| 运维 | `$devops` / `/devops` | 构建交付物、配置环境、发布与回滚 | CI/CD 或部署方案、变更与回滚记录 |
| 生产巡检 | `$sentinel` / `/sentinel` | 发布后验证、定期巡检或排查异常 | 巡检声明、健康报告、异常证据 |
| 前端体验 | `$ued` / `/ued` | Story 包含页面、交互或数据展示 | 页面实现、交互与接口联调记录 |
| 重构 | `$refactor` / `/refactor` | 改进模块边界或降低技术债 | 重构范围、实施步骤、行为保持验证 |

技能提供角色和流程。启动单个会话时，可以按阶段依次指定技能。多个独立 Story 可各自使用分支、Worktree 和会话。提交、发布、巡检等外部操作以请求的授权和项目实际环境为准。

```mermaid
flowchart TD
    A["人明确业务目标和约束"] --> B["arch 概要设计"]
    B --> C["pm 拆 Story 和验收标准"]
    C --> D["dev 实现与本地自测"]
    D --> E["qa 验收验证与一致性审查"]
    E --> F["评审、提审与测试环境验证"]
    F --> G["devops 生产发布与回滚准备"]
    G --> H["sentinel 发布后验证与巡检"]
    E -->|验收未通过| D
    F -->|设计有偏差| B
    H -->|业务规则需调整| C
```

## 设计与 Story

### 用 arch 定义问题和设计边界

输入业务目标、用户场景、技术边界和已有材料。在 `docs/design/` 说明领域术语、模块边界、关键业务规则、数据和接口、异常场景。涉及历史数据或配置变化时，写清兼容策略。设计文档按架构技能的版本规则命名，例如 `task_api_design_v1.0.md`。

> `$arch` 请阅读 `AGENTS.md`、`GLOSSARY.md` 和现有任务模块。为「完成任务」定义概要设计，明确合法的状态变化、重复请求行为、数据库兼容方案、HTTP 响应和待确认的业务规则。输出到 `docs/design/`。

设计变动包含尚未实证的关键假设时，在 `docs/analysis/` 记录动议，按 `research → proposal → adopted` 推进。先用 POC 验证假设，再更新正式设计。设计版本变化时，检查受影响的 Story、代码和测试。运行对应架构技能提供的文档结构检查，参考 [设计变更流程](.codex/skills/arch/references/design_iteration_sop.md)。

### 用 pm 把设计拆成可交付的 Story

为每个 Story 写明用户场景、设计版本和章节、范围、依赖、验收标准和实施顺序。需要补充详细设计时，列出接口、数据变化、兼容约定和对应的验证计划。设计中的关键假设仍待 POC 验证时，先拆 POC Story。Story 保存在 `docs/scrum/story/`，看板从 Story 和 Epic 状态生成。

> `$pm` 根据已定稿的任务设计拆出一条可独立交付的 Story。每条验收标准写出前置状态、操作和预期结果，注明适合用单元、接口、集成或人工验收验证。列出前置依赖和设计出处。

例如，「用户完成一项待办任务」可以验收三件事：允许的状态转换成功、重复请求符合设计规定、无效任务编号返回契约定义的错误。评审时逐条确认，而非只看整体测试数量。

## 开发第一个 Story

### 创建开发分支与 Worktree

在已有初始提交的项目里，可将并行任务放到不同 Worktree。示例用 `story-1-01` 作为标识：

```bash
git status --short --branch
mkdir -p .worktrees
git worktree add -b codex/story-1-01 .worktrees/story-1-01 HEAD
git worktree list
cd .worktrees/story-1-01
codex
```

用桌面端时，可以在对应项目的独立工作区开启新会话。不同 Worktree 如果需要同时启动服务，分别设置应用端口，使用隔离的测试库或数据范围。完成评审并确认工作树没有待保留的修改后，可从项目根目录运行 `git worktree remove .worktrees/story-1-01`。

### 意图对齐、实现与自测

1. 将 Story 路径和设计参考交给 `$dev`。请它先列出对目标、验收标准、影响范围和测试计划的理解。
2. 确认业务规则和操作范围，再开始实现。优先从最小的可验证切片入手，例如先走通领域状态转换，再接通 API 与数据库。
3. 按业务模块与文件职责组织实现。HTTP DTO 在接口层，命令、查询与结果在应用层，聚合和值对象在领域层，Mapper XML 和持久化对象在基础设施层。
4. 实现后运行 `mvn test`，根据项目已配置的插件或 profile 运行 `mvn verify`。使用团队 Maven 配置时加 `-s`。交付时列出变更、运行过的命令、每条验收标准的证据和剩余风险。

> `$dev` 请读取指定 Story、设计和 `AGENTS.md`，先列出你对验收标准、兼容性及测试范围的理解。确认后实现并运行本地 Maven 验证。对未完成的验收项给出具体原因，保留其待验证状态。

## QA 分层验证与追溯

| 层级 | 验证对象 | Java 项目中的执行方式 |
| --- | --- | --- |
| UT | 领域规则、状态转移、应用用例边界 | 用 JUnit 测试普通 Java 对象和应用服务 |
| API | 请求校验、响应结构、状态码、异常契约 | 用 MockMvc 验证接口，样例使用 H2 |
| SIT | Mapper SQL、真实 MySQL 语义、ZooKeeper 配置导入及完整连接 | 用隔离的 MySQL、ZooKeeper 和项目配置的 Maven 集成测试 profile |
| UAT | 从用户场景出发的端到端验收 | 在已确认的环境按 Story 逐项验收，记录构建版本和结果 |

> `$qa` 请按 Story 的验收标准列出测试矩阵，注明每条标准的测试层、用例、预期、运行结果和证据。先跑本地测试。涉及外部环境时，请先确认目标地址、测试账号、数据范围及清理方式。

`mvn test` 运行当前已配置的 Maven 测试。生成项目的测试 profile 使用 H2，覆盖健康端点及任务示例的创建、查询和校验。需要自动运行 SIT 时，在项目 POM 中配置相应测试及 profile。覆盖率由具体项目设置和采集，例如使用 JaCoCo。原流程中的 UT 50%、API 100%、SIT 90%、UAT 85% 可作为曾用的质量目标参考，使用前确认覆盖口径、门槛和采集方式。

每条用例记录对应的 Story 或 Epic，并在验收矩阵记录依据的设计版本和章节。设计升版、章节移动或 Story 退役时，`$qa` 检查旧用例是否应更新、保留或退役。Java 项目的追溯可从验收矩阵和 JUnit 用例名开始，配套静态脚本需要先确认支持该项目。

## 一致性检查与代码评审

1. 用 `$spec-xchecker` 对照设计、Story、代码和测试。逐条检查业务约束是否进入实现，是否有测试覆盖关键正反路径，是否存在实现与设计不符的行为。
2. 用 `$qa` 审核接口、数据和配置变更的验证证据。涉及迁移、ZooKeeper 配置、权限或回滚时，请评审人检查上线方案。
3. 用 `$pm` 更新 Story 状态和关联的验收结果。看板是项目工件的视图，状态以 Story 文件和测试证据为准。
4. 用 `$commit` 生成提交信息和提审说明。说明应包含 Story、设计版本、变更内容、验证命令、结果及待完成事项。GitHub 使用 PR，GitLab 使用 MR，按仓库的实际托管流程执行。

> `$spec-xchecker` 请检查这条 Story 的 Design、Scrum、Code 和 Tests 是否一致。每项偏差列出对应的设计章节、验收标准和文件路径。仓库脚本无法识别的 Java 用例请做人工对照。

## 发布、回滚与巡检

### 提测与预发布

1. 从通过本地验证的变更生成测试制品，例如 Maven JAR 或项目流水线生成的镜像。记录提交 SHA、制品版本和目标环境。有快照标签约定的仓库可用 `snapshot-mr-<iid>` 或对应的 PR 编号。
2. 用 `$devops` 检查测试环境配置、数据库变更、ZooKeeper 配置、测试数据和回滚条件。项目有实际部署工作流时，按其流程部署。
3. 用 `$qa` 在测试环境执行 Story 对应的 API、SIT 和 UAT 验证。记录制品版本和结果。验收失败时，把问题、复现条件和修复后应补跑的用例反馈给 `$dev`。

### 正式发布与回滚

1. 合并前确认评审和验收通过。正式制品关联版本和提交记录。部署前由负责人确认生效时间、目标环境、变更清单、观测指标和回滚方案。
2. 发布时核对实例健康、日志、关键 API、依赖状态及数据库迁移结果。按项目约定做分批或灰度验证。
3. 发布或生产验证失败时，按事先确认的触发条件停止放量。回滚到已知可用的制品和兼容配置，核对数据库和 ZooKeeper 配置可否安全恢复。回滚后复测关键路径并保留事件记录。

> `$devops` 请基于这次 Story 和实际流水线拟定发布计划，列出制品、配置变更、数据库操作、关键验证项、回滚触发条件和回滚命令。先给出可审查的计划。

### 发布后验证与持续巡检

用 `$sentinel` 规划服务健康、关键业务接口、依赖状态和数据一致性检查。首次接入请它按技能引导选择目标、探针和阈值，生成可审查的巡检声明。已有声明时，先验证它指向正确目标、使用受控凭据，且测试请求不会修改生产数据。定时执行使用项目部署的调度和确定性巡检引擎。报告记录时间、版本、检查结果、异常证据和处理建议。

> `$sentinel` 请为当前服务设计一个发布后巡检声明。覆盖健康端点、一个只读业务 API 和数据源可用性，列出探针、阈值和失败分级。等我确认目标和环境后再运行。

## 使用故障排查

| 现象 | 排查 |
| --- | --- |
| 技能列表没有项目技能 | 从生成项目根目录打开会话，检查 `.agents/skills` 的链接和目标下的 `SKILL.md`。Claude Code 检查 `.claude/skills` |
| AI 输出与需求不一致 | 把 Story、设计版本和验收标准一起交给技能，先做意图对齐，再要求补齐缺失的证据 |
| 本地测试通过，SIT 失败 | 核对运行 profile、MySQL 方言和建表版本、ZooKeeper 配置节点及环境差异 |
| 发布失败 | 保留制品版本、变更和可观测证据，按计划停止放量或回滚，再复测 |
| 看板和实际进展不同 | 用 `$pm` 核对源 Story、验收签字和状态，再重新生成衍生视图 |

## 维护项目规范

脚手架在生成时将团队通用规范和 Java 服务规范合成项目根目录的 `AGENTS.md`。需要新增共享规则时，更新脚手架下的 `templates/common/AGENTS.md` 或 `templates/spring_boot/AGENTS.md`。已有项目可从脚手架仓库根目录同步共享章节。先预览差异，确认后再应用：

```bash
python3 scripts/sync_standards.py --project ../task-service
python3 scripts/sync_standards.py --project ../task-service --apply
git -C ../task-service diff -- AGENTS.md
```

同步会更新团队通用规范、Java 服务规范与 DDD 领域模型三个章节，并保留「项目专属约定」及共享章节之外的内容。若共享章节内有项目专用规则，请根据预览先将其移入「项目专属约定」。早期项目或已重排标题的项目可对照模板手动合并。

设计、Story 拆分、测试分层和团队协作的详细背景见 [AI-Native 开发方法论](docs/guides/ai_native_development_guide_book.md)。
