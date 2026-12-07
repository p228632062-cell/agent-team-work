# Java 后端示例

任务服务展示 Spring Boot、MyBatis-Plus、MySQL 和 ZooKeeper 配置中心的应用方式。使用 Java 17、Maven 和 `.yml` 配置。关于从脚手架创建独立项目，见 [开发操作手册](../../GUIDE.md)。

## 验证示例

在本目录执行：

```bash
mvn test
```

测试使用 `test` profile 和 H2，验证创建、查询、非法标题、缺失任务和健康端点。若团队提供 Maven 配置，用 `mvn -s /path/to/settings.xml test`。

## 启动示例

在本地 MySQL 建好示例库和应用账号，用具有建表权限的账号在该库执行 [schema.sql](src/main/resources/schema.sql)。设置实际的 `DB_PASSWORD` 后启动：

```bash
export SPRING_PROFILES_ACTIVE=local
export DB_URL='jdbc:mysql://127.0.0.1:3306/backend_example'
export DB_USERNAME='app_user'
mvn spring-boot:run
```

默认运行模式从 ZooKeeper 读取配置，服务配置路径为 `/config/backend-example`。使用该模式时，取消 `local` profile，用 `ZOOKEEPER_CONNECT_STRING` 指定配置中心地址，并配置 MySQL 数据源。凭据由运行环境注入。

在另一个终端验证：

```bash
curl -fsS http://localhost:8080/actuator/health
curl -i http://localhost:8080/tasks \
  -H 'Content-Type: application/json' \
  -d '{"title":"Review the design"}'
```

创建成功返回 `201 Created` 和 `Location` 响应头。用 `GET` 访问该地址可读取任务。标题必填且最多 120 个字符，校验失败返回 `400`，查不到任务时返回 `404`。

## 维护 Mapper SQL

创建和查询任务的 SQL 都在 [TaskMapper.xml](src/main/resources/mapper/task/TaskMapper.xml)，
其中注明接口用途、参数和返回行为。XML 的 `namespace` 对应 `TaskMapper` 的完整类名，
语句的 `id` 对应方法名，字段映射集中在 `resultMap`。

脚手架生成新服务时复用这里的任务模块、Mapper XML、建表脚本和测试，并改写 Java
包名和 XML 映射。修改这份示例后，分别在示例和新生成项目执行 `mvn test`。

## 代码结构

业务模块位于 `src/main/java/com/example/backendexample/task/`。

| 包 | 职责 |
| --- | --- |
| `interfaces` | HTTP 路由、请求和响应 DTO |
| `application` | 创建和查询用例 |
| `domain` | 任务模型、标题约束和仓储接口 |
| `infrastructure` | MyBatis-Plus Mapper、持久化对象和仓储实现 |
