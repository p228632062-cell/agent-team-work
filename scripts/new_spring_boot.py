#!/usr/bin/env python3
"""Create a standalone Spring Boot project with the repository's AI workflows."""

import argparse
import os
from pathlib import Path
import re
from shutil import copyfile
import subprocess
from tempfile import TemporaryDirectory


ROOT = Path(__file__).resolve().parents[1]
EXAMPLE_SOURCE = ROOT / "examples/backend/src"
EXAMPLE_PACKAGE = "com.example.backendexample"
EXAMPLE_APPLICATION = "BackendExampleApplication"
DEFAULT_BOOT_VERSION = "3.5.16"
SHARED_FILES = (".claude", ".codex", "LICENSE")
PROJECT_FILES = (".gitignore", "GUIDE.md", "docs/guides/ai_native_development_guide_book.md")
JAVA_KEYWORDS = frozenset("""
    abstract assert boolean break byte case catch char class const continue default do
    double else enum extends final finally float for goto if implements import instanceof
    int interface long native new package private protected public return short static
    strictfp super switch synchronized this throw throws transient try void volatile while
    true false null
""".split())

POM = """<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>{boot_version}</version>
        <relativePath/>
    </parent>
    <groupId>{group}</groupId>
    <artifactId>{name}</artifactId>
    <version>0.1.0-SNAPSHOT</version>
    <properties>
        <java.version>17</java.version>
        <spring-cloud.version>2025.0.3</spring-cloud.version>
        <mybatis-plus.version>3.5.18</mybatis-plus.version>
    </properties>
    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.cloud</groupId>
                <artifactId>spring-cloud-dependencies</artifactId>
                <version>${{spring-cloud.version}}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-starter-zookeeper-config</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
        <dependency>
            <groupId>com.baomidou</groupId>
            <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
            <version>${{mybatis-plus.version}}</version>
        </dependency>
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
"""

def create_service(project, name, group, package, boot_version):
    application = "".join(part.capitalize() for part in name.split("-")) + "Application"
    package_path = Path(*package.split("."))
    main = project / "src/main/java" / package_path
    tests = project / "src/test/java" / package_path
    resources = project / "src/main/resources"
    test_resources = project / "src/test/resources"
    for directory in (main, tests, resources, test_resources):
        directory.mkdir(parents=True)

    (project / "pom.xml").write_text(
        POM.format(name=name, group=group, boot_version=boot_version), encoding="utf-8"
    )
    (main / f"{application}.java").write_text(f"""package {package};

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class {application} {{
    public static void main(String[] args) {{
        SpringApplication.run({application}.class, args);
    }}
}}
""", encoding="utf-8")
    example_package_path = Path(*EXAMPLE_PACKAGE.split("."))
    example_task = EXAMPLE_SOURCE / "main/java" / example_package_path / "task"
    for source in sorted(example_task.rglob("*.java")):
        destination = main / "task" / source.relative_to(example_task)
        destination.parent.mkdir(parents=True, exist_ok=True)
        destination.write_text(
            source.read_text(encoding="utf-8").replace(EXAMPLE_PACKAGE, package),
            encoding="utf-8",
        )

    example_tests = EXAMPLE_SOURCE / "test/java" / example_package_path
    for source in sorted(example_tests.rglob("*.java")):
        relative = source.relative_to(example_tests)
        destination = tests / relative.with_name(relative.name.replace(EXAMPLE_APPLICATION, application))
        destination.parent.mkdir(parents=True, exist_ok=True)
        destination.write_text(
            source.read_text(encoding="utf-8")
            .replace(EXAMPLE_PACKAGE, package)
            .replace(EXAMPLE_APPLICATION, application),
            encoding="utf-8",
        )

    task_mapper = Path("mapper/task/TaskMapper.xml")
    (resources / task_mapper).parent.mkdir(parents=True, exist_ok=True)
    (resources / task_mapper).write_text(
        (EXAMPLE_SOURCE / "main/resources" / task_mapper)
        .read_text(encoding="utf-8").replace(EXAMPLE_PACKAGE, package),
        encoding="utf-8",
    )
    schema = Path("db/schema/task.sql")
    (resources / schema).parent.mkdir(parents=True, exist_ok=True)
    copyfile(EXAMPLE_SOURCE / "main/resources" / schema, resources / schema)
    copyfile(EXAMPLE_SOURCE.parent / "GLOSSARY.md", project / "GLOSSARY.md")

    (resources / "application.yml").write_text(f"""spring:
  application:
    name: {name}
  datasource:
    url: "${{DB_URL}}"
    username: "${{DB_USERNAME}}"
    password: "${{DB_PASSWORD}}"
mybatis-plus:
  mapper-locations: "classpath*:/mapper/**/*.xml"
---
spring:
  config:
    activate:
      on-profile: "!local & !test"
    import: "zookeeper:${{ZOOKEEPER_CONNECT_STRING:127.0.0.1:2181}}"
""", encoding="utf-8")
    zookeeper_disabled = """\
  cloud:
    zookeeper:
      enabled: false
      config:
        enabled: false
"""
    (resources / "application-local.yml").write_text(
        "spring:\n" + zookeeper_disabled, encoding="utf-8"
    )
    copyfile(
        EXAMPLE_SOURCE / "test/resources/application-test.yml",
        test_resources / "application-test.yml",
    )
    templates = ROOT / "templates"
    guidance = [
        (templates / scope / "AGENTS.md").read_text(encoding="utf-8").strip()
        for scope in ("common", "spring_boot")
    ]
    (project / "AGENTS.md").write_text(
        "# 项目工作指南\n\n" + "\n\n".join(guidance) + "\n", encoding="utf-8"
    )
    (project / "CLAUDE.md").write_text("# 项目工作指南\n\n@AGENTS.md\n", encoding="utf-8")
    with (project / ".gitignore").open("a", encoding="utf-8") as ignore:
        ignore.write("\n# Maven and Java\ntarget/\n*.class\n*.iml\n.worktrees/\n")
    (project / "README.md").write_text(f"""# {name}

本项目由 agent-team-work 生成，默认使用 Java 17、Maven、Spring Boot、
MyBatis-Plus、MySQL 和 ZooKeeper，应用配置使用 `application.yml`。

```bash
mvn test
```

测试使用 `application-test.yml` 和 H2 内存数据库，覆盖健康检查、任务创建和查询、
无效标题及任务不存在。任务的具体 SQL 和维护注释放在
[`mapper/task/TaskMapper.xml`](src/main/resources/mapper/task/TaskMapper.xml)。

默认启动会从 ZooKeeper 加载配置。设置 `ZOOKEEPER_CONNECT_STRING`
（默认 `127.0.0.1:2181`）。全局配置放在 `/config/application`，
服务专属配置放在 `/config/{name}`。Spring Cloud Zookeeper 从这些路径
的子节点读取属性，例如 `/config/{name}/spring.datasource.url`。
敏感值通过部署环境注入。

启动前创建 MySQL 数据库及应用账号，用具有建表权限的账号在该库执行
[`db/schema/task.sql`](src/main/resources/db/schema/task.sql)。本地直连 MySQL 时启用 `local` profile。

```bash
export SPRING_PROFILES_ACTIVE=local
export DB_URL='jdbc:mysql://127.0.0.1:3306/{name.replace("-", "_")}'
export DB_USERNAME='app_user'
# 将实际密码提供给 DB_PASSWORD 后启动服务。
mvn spring-boot:run
```

如果团队提供独立的 Maven `settings.xml`，替换下方路径后执行：

```bash
maven_settings="/absolute/path/to/settings.xml"
mvn -s "$maven_settings" test
mvn -s "$maven_settings" spring-boot:run
```

在另一终端执行 `curl -fsS http://localhost:8080/actuator/health`。可以用
`POST /tasks` 提交 JSON `{{"title":"Review the design"}}`，再访问返回的 `Location` 查询任务。
如果端口已占用，使用 `SERVER_PORT=8081 mvn spring-boot:run`。

任务展示按业务模块、DDD 层和文件职责分包。用例服务在 `task/application/service`，
领域聚合和值对象在 `task/domain/model`，表行实体在
`task/infrastructure/persistence/entity`，转换器在各层的 `converter` 包。
业务术语见 [GLOSSARY.md](GLOSSARY.md)。

从项目根目录打开 Codex，用 `$arch` 定义首个用例、`$pm` 整理验收标准、
`$dev` 实现。项目规范见 [AGENTS.md](AGENTS.md)。详细使用步骤见
[AI 团队角色与调用](GUIDE.md#ai-团队角色与调用)、
[QA 分层验证](GUIDE.md#qa-分层验证与追溯) 和
[发布、回滚与巡检](GUIDE.md#发布回滚与巡检)。
""", encoding="utf-8")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("name", help="artifactId, e.g. task-service")
    parser.add_argument("--group", default="com.example", help="Maven groupId")
    parser.add_argument("--output", type=Path, help="new project directory (default: ./NAME)")
    parser.add_argument("--boot-version", default=DEFAULT_BOOT_VERSION, help="Spring Boot 3.5.x version")
    args = parser.parse_args()

    if not re.fullmatch(r"[a-z][a-z0-9]*(?:-[a-z0-9]+)*", args.name):
        parser.error("name must start with a lowercase letter and contain lowercase letters, digits, or single hyphens")
    if not re.fullmatch(r"[a-z][a-z0-9]*(?:\.[a-z][a-z0-9]*)+", args.group):
        parser.error("group must use dotted lowercase identifiers, e.g. com.example")
    if not re.fullmatch(r"3\.5\.\d+", args.boot_version):
        parser.error("boot-version must be a Spring Boot 3.5.x release")

    package = f"{args.group}.{args.name.replace('-', '')}"
    if JAVA_KEYWORDS.intersection(package.split(".")):
        parser.error("generated package contains a Java reserved word; choose another group or name")

    target = (args.output or Path(args.name)).expanduser().absolute()
    if target.exists() or target.is_symlink():
        parser.error(f"output already exists: {target}")
    if not target.parent.is_dir():
        parser.error(f"output parent does not exist: {target.parent}")

    try:
        with TemporaryDirectory(prefix=".spring-boot-", dir=target.parent) as staging:
            project = Path(staging) / "project"
            project.mkdir()
            archive = subprocess.check_output(["git", "-C", str(ROOT), "archive", "HEAD", *SHARED_FILES])
            subprocess.run(
                ["tar", "-xf", "-", "-C", str(project)],
                input=archive,
                env={**os.environ, "LC_ALL": "C"},
                check=True,
            )
            for project_file in PROJECT_FILES:
                destination = project / project_file
                destination.parent.mkdir(parents=True, exist_ok=True)
                copyfile(ROOT / project_file, destination)
            create_service(project, args.name, args.group, package, args.boot_version)
            (project / ".agents").mkdir()
            (project / ".agents/skills").symlink_to("../.codex/skills", target_is_directory=True)
            subprocess.run(["git", "init", "-q", "-b", "main", str(project)], check=True)
            target.mkdir()
            try:
                project.rename(target)
            except OSError:
                target.rmdir()
                raise
    except (OSError, subprocess.CalledProcessError) as error:
        parser.exit(1, f"Could not generate project: {error}\n")

    print(f"Created {target}")
    print("Open this directory in Codex, or run mvn test from the project root.")


if __name__ == "__main__":
    main()
