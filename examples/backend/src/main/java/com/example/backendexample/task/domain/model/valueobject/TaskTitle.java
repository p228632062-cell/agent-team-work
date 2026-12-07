package com.example.backendexample.task.domain.model.valueobject;

import com.example.backendexample.task.domain.exception.InvalidTaskTitleException;

public record TaskTitle(String value) {
    private static final int MAX_LENGTH = 120;

    public TaskTitle {
        if (value == null || value.isBlank()) {
            throw new InvalidTaskTitleException("Task title is required");
        }
        value = value.strip();
        if (value.codePointCount(0, value.length()) > MAX_LENGTH) {
            throw new InvalidTaskTitleException("Task title must have at most " + MAX_LENGTH + " characters");
        }
    }
}
