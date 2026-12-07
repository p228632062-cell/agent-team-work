package com.example.backendexample.task.infrastructure.persistence.converter;

import java.util.UUID;

import com.example.backendexample.task.domain.model.aggregate.Task;
import com.example.backendexample.task.domain.model.valueobject.TaskId;
import com.example.backendexample.task.domain.model.valueobject.TaskTitle;

import com.example.backendexample.task.infrastructure.persistence.entity.TaskRow;

/** 在领域聚合和 tasks 表行之间转换。数据库中的 UUID 以字符串存储。 */
public final class TaskPersistenceConverter {
    private TaskPersistenceConverter() {
    }

    public static TaskRow toRow(Task task) {
        return new TaskRow(task.id().value().toString(), task.title().value());
    }

    public static Task toDomain(TaskRow row) {
        try {
            return Task.restore(new TaskId(UUID.fromString(row.getId())), new TaskTitle(row.getTitle()));
        } catch (IllegalArgumentException error) {
            throw new IllegalStateException("Invalid persisted task: " + row.getId(), error);
        }
    }
}
