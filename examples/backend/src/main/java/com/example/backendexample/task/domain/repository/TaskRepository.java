package com.example.backendexample.task.domain.repository;

import java.util.Optional;

import com.example.backendexample.task.domain.model.aggregate.Task;
import com.example.backendexample.task.domain.model.valueobject.TaskId;

public interface TaskRepository {
    void add(Task task);

    Optional<Task> findById(TaskId id);
}
