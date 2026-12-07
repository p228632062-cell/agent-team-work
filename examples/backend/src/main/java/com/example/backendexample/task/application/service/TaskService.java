package com.example.backendexample.task.application.service;

import java.util.Optional;

import com.example.backendexample.task.application.command.CreateTaskCommand;
import com.example.backendexample.task.application.converter.TaskResultConverter;
import com.example.backendexample.task.application.query.FindTaskQuery;
import com.example.backendexample.task.application.result.TaskResult;
import com.example.backendexample.task.domain.model.aggregate.Task;
import com.example.backendexample.task.domain.model.valueobject.TaskId;
import com.example.backendexample.task.domain.repository.TaskRepository;
import com.example.backendexample.task.domain.model.valueobject.TaskTitle;
import org.springframework.stereotype.Service;

@Service
public class TaskService {
    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public TaskResult create(CreateTaskCommand command) {
        Task task = Task.create(new TaskTitle(command.title()));
        repository.add(task);
        return TaskResultConverter.toResult(task);
    }

    public Optional<TaskResult> find(FindTaskQuery query) {
        return repository.findById(new TaskId(query.id())).map(TaskResultConverter::toResult);
    }
}
