-- 任务示例表。id 由领域层生成 UUID，title 存储经校验并去掉首尾空白的标题。
CREATE TABLE IF NOT EXISTS tasks (
    id VARCHAR(36) PRIMARY KEY,
    title VARCHAR(120) NOT NULL
);
