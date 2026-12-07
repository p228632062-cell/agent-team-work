package com.example.backendexample.task.domain.model.aggregate;

import java.util.Objects;

import com.example.backendexample.task.domain.model.valueobject.TaskId;
import com.example.backendexample.task.domain.model.valueobject.TaskTitle;

/** 任务聚合根。任务编号标识同一任务，标题规则由值对象维护。 */
public final class Task {
    private final TaskId id;
    private final TaskTitle title;

    private Task(TaskId id, TaskTitle title) {
        this.id = Objects.requireNonNull(id);
        this.title = Objects.requireNonNull(title);
    }

    public static Task create(TaskTitle title) {
        return new Task(TaskId.generate(), title);
    }

    public static Task restore(TaskId id, TaskTitle title) {
        return new Task(id, title);
    }

    public TaskId id() {
        return id;
    }

    public TaskTitle title() {
        return title;
    }
}
