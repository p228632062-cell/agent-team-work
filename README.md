# agent-team-work

面向 Java 服务的 AI-Native 脚手架。一次生成 Spring Boot 工程、项目规范和 Codex / Claude Code 技能，从第一个业务用例开始开发。

默认技术栈为 Java 17、Maven、Spring Boot 3.5、MyBatis-Plus、MySQL 和 ZooKeeper 配置中心。应用配置使用 `.yml`，生成项目按 DDD 约定组织业务代码。

## 一键创建 Spring Boot 服务

本机准备 Python 3.10+、Git、tar、Java 17 和 Maven。在本仓库根目录执行：

```bash
python3 scripts/new_spring_boot.py task-service --group com.example --output ../task-service
cd ../task-service
mvn test
```

目标目录需要尚未创建。生成器会初始化独立 Git 仓库。首次 Maven 构建需要取得依赖。如果有团队的 Maven 配置，使用 `mvn -s /path/to/settings.xml test`。

生成项目带有任务创建和查询示例、建表脚本以及含功能注释的 Mapper XML。测试使用 H2 内存库。默认运行时从 ZooKeeper 加载配置。本地直连 MySQL 时启用 `local` profile，并设置 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD`。两种启动方式见 [操作手册](GUIDE.md#启动服务)。

## 仓库入口

| 路径 | 用途 |
| --- | --- |
| [scripts/new_spring_boot.py](scripts/new_spring_boot.py) | 生成独立的 Spring Boot 服务 |
| [templates/common/AGENTS.md](templates/common/AGENTS.md) | 团队通用规范 |
| [templates/spring_boot/AGENTS.md](templates/spring_boot/AGENTS.md) | Java 服务和 DDD 规范 |
| [examples/backend/](examples/backend/) | 可运行的 Java 任务服务，展示 DDD 分层和 MyBatis-Plus 持久化 |
| `.codex/skills/`、`.claude/skills/` | 架构、项目管理、开发、QA、发布和巡检技能 |
| [GUIDE.md](GUIDE.md) | 创建和运行项目、AI 角色、Story 开发、测试、评审、发布与巡检 |
| [方法论手册](docs/guides/ai_native_development_guide_book.md) | 设计驱动、测试分层、协作和交付方法 |

在 Codex 桌面端打开**生成项目的根目录**，或从该目录执行 `codex`。先用 `$arch` 定义首个用例，再用 `$pm` 拆 Story、`$dev` 实现和验证。

完整的技能调用、输入和交付物见 [AI 团队角色与调用](GUIDE.md#ai-团队角色与调用)。
日常开发可从 [第一个 Story](GUIDE.md#开发第一个-story) 开始，提交前查阅
[QA 分层验证](GUIDE.md#qa-分层验证与追溯) 和 [一致性检查](GUIDE.md#一致性检查与代码评审)。
