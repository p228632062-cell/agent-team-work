## Java 服务规范

- 技术栈为 Java 17、Maven、Spring Boot、MyBatis-Plus、MySQL 和 ZooKeeper。遵循 Java 命名习惯，统一使用四个空格缩进。
- 源码在 `src/main/java`，JUnit 测试在 `src/test/java`，应用配置在 `src/main/resources`。新增 Mapper 时用 `@Mapper` 注册。
- 将业务 SQL 维护在 `src/main/resources/mapper/<模块>/` 下的 Mapper XML。每条语句注明业务用途、关键参数、结果或受影响行数，以及有业务影响的筛选或排序约束。改动 SQL 时同步更新 Mapper 方法、映射、注释及测试。
- 使用 `mvn test` 验证、`mvn package` 打包、`mvn spring-boot:run` 启动。有指定 Maven 配置时，用 `mvn -s <settings.xml路径> <目标>`。
- 使用技能时，将其中的示例命令和目录映射到本项目的 Maven、Java 和 JUnit 约定。依赖其他框架的检查脚本应先确认支持当前项目，再决定是否执行。
- 默认从 ZooKeeper 加载共享配置。使用 `ZOOKEEPER_CONNECT_STRING` 指定地址。本地直连使用 `local` profile 和 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD`。
- 示例接口和健康端点使用 `test` profile 和 H2 内存数据库。涉及 MySQL 方言、索引或事务行为的用例使用独立的 MySQL 测试库。

## DDD 领域模型

- 先根据业务能力划分模块，统一代码、接口和设计文档中的业务术语。模块内按职责组织 `interfaces`、`application`、`domain` 和 `infrastructure` 包，按用例需要创建。
- 层内继续按文件职责分包。HTTP 下分 `controller`、`request`、`response`、`converter`。应用层分 `service`、`command`、`query`、`result`、`converter`。模型和服务分别放入各自的包。
- 领域模型下分 `aggregate`、`valueobject`，随用例需要再加入 `entity`。领域服务、仓储契约和领域异常分别放在 `domain/service`、`domain/repository`、`domain/exception`。
- 持久化层按 `entity`、`mapper`、`converter`、`repository` 分包。建表脚本放在 `src/main/resources/db/schema`，测试按业务模块和被测职责组织。
- `interfaces` 负责 HTTP 协议、参数校验和 DTO 转换。Controller 调用应用层。
- `application` 按用例编排领域行为、仓储和事务。业务不变量由领域模型维护。
- `domain` 用实体和值对象承载行为与约束。需要统一维护一致性时，由聚合根管理状态变更。领域类保持普通 Java 类型，避免依赖 Web、Spring、MyBatis-Plus 或数据库结构。
- `infrastructure` 实现领域仓储接口，包含 Mapper、持久化对象及其转换。API DTO、领域对象和持久化对象分别服务各自边界。
- 在所属边界显式转换模型。接口层转换 HTTP DTO 与应用命令、查询或结果，应用层将领域对象转换为用例结果，仓储实现负责领域对象和持久化对象的双向转换。恢复已有聚合时保留原有标识。
- 修改领域行为时，用单元测试覆盖业务不变量、合法状态变化和拒绝条件。

## 项目专属约定

创建项目后补充服务目标、模块边界和关键业务约束。
