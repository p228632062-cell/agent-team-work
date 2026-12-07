package com.example.backendexample.task.domain.exception;

/** 任务标题不符合领域约束。 */
public final class InvalidTaskTitleException extends IllegalArgumentException {
    public InvalidTaskTitleException(String message) {
        super(message);
    }
}
