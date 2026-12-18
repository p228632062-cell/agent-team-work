## Java 服务规范

- 技术栈为 Java 17、Maven、Spring Boot、MyBatis-Plus、MySQL 和 ZooKeeper。遵循 Java 命名习惯，统一使用四个空格缩进。
- 源码在 `src/main/java`，JUnit 测试在 `src/test/java`，应用配置在 `src/main/resources`。新增 Mapper 时用 `@Mapper` 注册。
- 将业务 SQL 维护在 `src/main/resources/mapper/<模块>/` 下的 Mapper XML。每条语句注明业务用途、关键参数、结果或受影响行数，以及有业务影响的筛选或排序约束。改动 SQL 时同步更新 Mapper 方法、映射、注释及测试。
- 使用 `mvn test` 验证、`mvn package` 打包、`mvn spring-boot:run` 启动。有指定 Maven 配置时，用 `mvn -s <settings.xml路径> <目标>`。
- 使用技能时，将其中的示例命令和目录映射到本项目的 Maven、Java 和 JUnit 约定。依赖其他框架的检查脚本应先确认支持当前项目，再决定是否执行。
- 默认从 ZooKeeper 加载共享配置。使用 `ZOOKEEPER_CONNECT_STRING` 指定地址。本地直连使用 `local` profile 和 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD`。
- 示例接口和健康端点使用 `test` profile 和 H2 内存数据库。涉及 MySQL 方言、索引或事务行为的用例使用独立的 MySQL 测试库。

### 枚举和常量目录及命名

- 领域枚举统一放在 `<模块>/domain/enums/`，独立顶层类名以 `Enum` 结尾，例如 `TaskStatusEnum.java`。领域常量放在 `<模块>/domain/constants/`，管理类名以单数 `Constant` 结尾，例如 `TaskTitleConstant.java`。禁止在实体、服务、控制器中嵌套定义业务枚举。
- 层内专用类型放在所属层的 `enums/` 或 `constants/`。跨领域通用技术定义分别使用 `common/enums/` 和 `common/constants/`。常量类使用 `final`、私有构造方法，常量使用 `public static final` 和 `UPPER_SNAKE_CASE`，集合必须不可变。相同数值但含义不同的限制单独命名。
- 重构时检查嵌套类引用、配置绑定、序列化、Mapper 类型路径与测试，保留已发布编码。

### Java 可读性与维护性

- 类型用 `UpperCamelCase`，方法、参数和字段用 `lowerCamelCase`，常量用 `UPPER_SNAKE_CASE`。每个源文件一个顶层类型，文件名与类型同名。使用显式 import，为分支和循环保留大括号。沿用项目的四空格缩进。 [Google Java Style Guide](https://google.github.io/styleguide/javaguide.html)
- Java 源码每行最多 120 列（含缩进），长 URL 和必须保持原样的文本可例外。方法签名、调用参数或链式调用过长时，在参数或调用边界换行。遇到长条件时，优先用命名清晰的布尔变量表达业务判断。
- 字段每行只声明一个，字段和方法的声明注解单独成行。方法签名、方法体和结束大括号分行，方法之间留一个空行。方法体内每行一个语句，分支和循环的语句放在独立行。
- 所有 Java 字段和方法都要在声明处添加中文备注，包括常量、私有字段、构造方法、访问器和重写方法。字段写清用途或业务含义，适用时注明单位、默认值、可空条件和业务约束。方法写清职责，适用时说明参数、返回值、异常和副作用。公开方法优先使用 Javadoc，长注释按句意换行，行为变更时同步更新。
- 方法名用动词表达意图，布尔名能读成判断条件。优先用早返回处理非法输入和缺失结果。使用能体现业务含义的参数类型，避免用布尔开关让同一个方法承担不同用例。
- 返回空集合表达无元素。查询可能缺失时，用 `Optional` 表达返回契约，避免将它用作实体字段或入参。捕获异常时明确处理、转换或继续抛出，转换时保留原因。公开契约在语义不明显时用 Javadoc 写清边界和失败条件。

### Spring、配置与持久化

- 对必需依赖使用构造器注入，依赖字段优先声明为 `final`。涉及多个写操作的事务放在应用用例入口，核对回滚规则，并通过 Spring 代理调用该入口。默认代理模式下，同类内部直接调用不会触发被调用方法上的事务。 [Spring 事务代理说明](https://docs.spring.io/spring/reference/7.0/data-access/transaction/declarative/first-example.html)
- 多项相关配置使用 `@ConfigurationProperties` 绑定为有类型的配置对象，校验必填值和范围。记录配置键、默认值和环境覆盖方式，配置变更时核对 ZooKeeper、环境变量和本地 profile 的实际取值。 [Spring Boot 3.5 外部化配置](https://docs.spring.io/spring-boot/3.5/reference/features/external-config.html)
- Mapper XML 用 `#{...}` 绑定数据值，并显式列出所需字段。动态列名或排序方向通过代码中的枚举或固定映射选取，禁止将前端字段、排序表达式或 SQL 片段直接传入 `${...}`。对更新和删除明确限定范围，并在用例依赖写入结果时检查受影响行数。 [MyBatis Mapper XML](https://mybatis.org/mybatis-3/sqlmap-xml.html) · [MyBatis-Plus SQL 安全说明](https://baomidou.com/en/reference/about-cve/)

### 共享组件与配置

- 在应用根包下使用 `common` 放跨领域的技术组件，按用途创建子包。例如 `common/security` 放通用认证和鉴权基础设施，`common/config/zookeeper` 放配置中心接入，`common/config/dubbo` 放 RPC 接入，`common/config/mysql` 放数据源和连接池接入，`common/enums` 放跨模块共用的技术枚举。每个职责独立成文件，按实际接入的能力建包。
- 通用鉴权组件负责身份提取、凭据验证和认证上下文，记录所有权、审批资格等业务权限由所属领域的用例或策略判断。共享技术包不得依赖具体领域模块。
- 应用启动配置放在 `src/main/resources/application*.yml`。新增独立配置文件时声明加载方式，标明配置前缀、默认值和必填项。ZooKeeper 配置中心与 Dubbo 注册中心分别管理用途及配置键。MySQL 数据源连接属于共享技术配置，表结构、Mapper XML 和持久化映射归所属领域。
- 枚举由能定义其语义的模块维护。任务状态、订单状态等业务枚举放在各自领域模型中。枚举值一旦用于数据库或外部接口，使用显式稳定编码，并评估新增、废弃和值迁移的兼容性。

### 单体模块边界与 Dubbo 拆分

- 当前以单体应用构建和部署。模块间通过提供方公开的应用接口及契约 DTO 进行本地调用。调用方通过自己的接口或适配器封装需要替换的跨模块依赖。禁止直接依赖其他模块的内部服务实现、领域实体、仓储、Mapper、表行对象或数据库表。
- 标记各模块的数据所有权。变更数据通过所属模块的应用接口完成。新增跨模块流程时记录事务边界和一致性要求，拆分前评估失败、并发与重复请求的处理方式。
- 拆分服务时，用 Dubbo 服务接口和 DTO 作为可独立版本化的跨进程契约。提供方适配器调用本领域用例，消费方在基础设施适配器访问远程服务，避免向调用方暴露内部领域模型。按接口定义错误、超时和幂等语义，重试策略依据操作是否可安全重复确定。 [Apache Dubbo 服务发现](https://dubbo.apache.org/en/overview/what/core-features/service-discovery/)
- 引入远程调用的 Story 应明确服务边界、契约版本、注册配置、降级行为和联调验证。业务层依赖已定义的端口或用例接口，Dubbo 注解、序列化和注册配置集中在接入层。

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
