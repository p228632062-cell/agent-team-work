package com.example.backendexample.task.application.query;

import java.util.UUID;

/** 按任务编号查询的用例输入。 */
public record FindTaskQuery(UUID id) {
}
