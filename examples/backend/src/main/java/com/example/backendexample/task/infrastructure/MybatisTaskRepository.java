package com.example.backendexample.task.infrastructure;

import java.util.Optional;
import java.util.UUID;

import com.example.backendexample.task.domain.Task;
import com.example.backendexample.task.domain.TaskRepository;
import org.springframework.stereotype.Repository;

@Repository
public class MybatisTaskRepository implements TaskRepository {
    private final TaskMapper mapper;

    public MybatisTaskRepository(TaskMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void add(Task task) {
        mapper.insertTask(new TaskRow(task.id().toString(), task.title()));
    }

    @Override
    public Optional<Task> findById(UUID id) {
        return Optional.ofNullable(mapper.selectTaskById(id.toString()))
            .map(row -> new Task(UUID.fromString(row.getId()), row.getTitle()));
    }
}
