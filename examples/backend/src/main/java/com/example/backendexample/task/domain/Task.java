package com.example.backendexample.task.domain;

import java.util.UUID;

public record Task(UUID id, String title) {
    public Task {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Task title is required");
        }
        title = title.strip();
        if (title.codePointCount(0, title.length()) > 120) {
            throw new IllegalArgumentException("Task title must have at most 120 characters");
        }
    }

    public static Task create(String title) {
        return new Task(UUID.randomUUID(), title);
    }
}
