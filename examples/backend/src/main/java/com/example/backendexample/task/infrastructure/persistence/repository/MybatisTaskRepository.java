package com.example.backendexample.task.infrastructure.persistence.repository;

import java.util.Optional;

import com.example.backendexample.task.domain.model.aggregate.Task;
import com.example.backendexample.task.domain.model.valueobject.TaskId;
import com.example.backendexample.task.domain.repository.TaskRepository;
import com.example.backendexample.task.infrastructure.persistence.converter.TaskPersistenceConverter;
import com.example.backendexample.task.infrastructure.persistence.mapper.TaskMapper;
import org.springframework.stereotype.Repository;

@Repository
public class MybatisTaskRepository implements TaskRepository {
    private final TaskMapper mapper;

    public MybatisTaskRepository(TaskMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void add(Task task) {
        mapper.insertTask(TaskPersistenceConverter.toRow(task));
    }

    @Override
    public Optional<Task> findById(TaskId id) {
        return Optional.ofNullable(mapper.selectTaskById(id.value().toString()))
            .map(TaskPersistenceConverter::toDomain);
    }
}
