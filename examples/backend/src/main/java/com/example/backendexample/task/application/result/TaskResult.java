package com.example.backendexample.task.application.result;

import java.util.UUID;

/** 供调用方读取的任务快照。 */
public record TaskResult(UUID id, String title) {
}
