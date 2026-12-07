package com.example.backendexample.task.domain;

import java.util.Optional;
import java.util.UUID;

public interface TaskRepository {
    void add(Task task);

    Optional<Task> findById(UUID id);
}
