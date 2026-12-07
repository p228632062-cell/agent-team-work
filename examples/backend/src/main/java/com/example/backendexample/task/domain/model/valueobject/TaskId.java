package com.example.backendexample.task.domain.model.valueobject;

import java.util.Objects;
import java.util.UUID;

public record TaskId(UUID value) {
    public TaskId {
        Objects.requireNonNull(value, "Task ID is required");
    }

    public static TaskId generate() {
        return new TaskId(UUID.randomUUID());
    }
}
