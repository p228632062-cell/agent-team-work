# 仓库工作指南

这是 Java 服务的 AI-Native 脚手架仓库。维护生成器、规范模板、技能和指南。业务功能在生成的独立项目里开发。

## 工作入口

- 修改生成流程时，使用 `scripts/new_spring_boot.py`。从仓库根目录执行 `python3 scripts/new_spring_boot.py task-service --output <新目录>` 验证。
- 修改团队规范时，编辑 `templates/common/AGENTS.md`。修改 Java、配置或 DDD 规则时，编辑 `templates/spring_boot/AGENTS.md`。生成器将两份模板写入新项目的 `AGENTS.md`。
- 修改开发流程时，同步检查 `README.md`、`GUIDE.md` 和生成项目的 README。Codex 和 Claude Code 的技能入口分别由 `.codex/skills/` 和 `.claude/skills/` 维护。
- `examples/backend/` 是独立的 Maven 示例工程，展示 Java 服务分层和数据持久化。修改示例时在该目录运行 `mvn test`。修改生成器时另建临时项目验证输出。

## 生成项目的约定

- 示例与生成项目按模块使用 `enums/` 和 `constants/`，枚举类名以 `Enum` 结尾，常量管理类名以 `Constant` 结尾。具体约定以 [团队模板](templates/common/AGENTS.md) 和 [Java 模板](templates/spring_boot/AGENTS.md) 为准。

- Java 17、Maven、Spring Boot、MyBatis-Plus、MySQL 和 ZooKeeper。Java 源码在 `src/main/java`，JUnit 测试在 `src/test/java`，应用配置采用 `.yml`。
- 按业务能力划分模块。领域模型维护业务不变量，应用层编排用例，接口层处理协议，基础设施层实现仓储。
- 在生成项目根目录运行 `mvn test` 或 `mvn verify`。团队有 Maven 配置时，使用 `mvn -s <settings.xml路径> <目标>`。
- 生成的健康端点测试使用 H2。实际 MySQL 和 ZooKeeper 验证使用隔离的本地实例，执行外部环境测试前先确认目标。
- 凭据通过环境注入。文档、模板、日志和评审记录中使用占位值。

提交说明使用带作用域的 Conventional Commit 风格。评审说明包含影响范围、验证结果和待配置的外部依赖。
