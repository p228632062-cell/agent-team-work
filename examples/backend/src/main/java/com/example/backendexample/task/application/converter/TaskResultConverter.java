package com.example.backendexample.task.application.converter;

import com.example.backendexample.task.application.result.TaskResult;
import com.example.backendexample.task.domain.model.aggregate.Task;

/** 将领域聚合转换为应用层用例结果。 */
public final class TaskResultConverter {
    private TaskResultConverter() {
    }

    public static TaskResult toResult(Task task) {
        return new TaskResult(task.id().value(), task.title().value());
    }
}
