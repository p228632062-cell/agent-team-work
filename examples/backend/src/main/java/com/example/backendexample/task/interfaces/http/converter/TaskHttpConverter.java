package com.example.backendexample.task.interfaces.http.converter;

import com.example.backendexample.task.application.command.CreateTaskCommand;
import com.example.backendexample.task.application.result.TaskResult;
import com.example.backendexample.task.interfaces.http.request.CreateTaskRequest;
import com.example.backendexample.task.interfaces.http.response.TaskResponse;

/** 在 HTTP DTO 和应用用例模型之间转换。 */
public final class TaskHttpConverter {
    private TaskHttpConverter() {
    }

    public static CreateTaskCommand toCommand(CreateTaskRequest request) {
        return new CreateTaskCommand(request.title());
    }

    public static TaskResponse toResponse(TaskResult result) {
        return new TaskResponse(result.id(), result.title());
    }
}
