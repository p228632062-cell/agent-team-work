package com.example.backendexample.task.interfaces.http.response;

import java.util.UUID;

/** 任务接口返回的 JSON 内容。 */
public record TaskResponse(UUID id, String title) {
}
