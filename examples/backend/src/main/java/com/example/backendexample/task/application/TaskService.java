package com.example.backendexample.task.application;

import java.util.Optional;
import java.util.UUID;

import com.example.backendexample.task.domain.Task;
import com.example.backendexample.task.domain.TaskRepository;
import org.springframework.stereotype.Service;

@Service
public class TaskService {
    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public Task create(String title) {
        Task task = Task.create(title);
        repository.add(task);
        return task;
    }

    public Optional<Task> findById(UUID id) {
        return repository.findById(id);
    }
}
