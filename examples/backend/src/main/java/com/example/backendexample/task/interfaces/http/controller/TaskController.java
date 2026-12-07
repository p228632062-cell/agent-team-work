package com.example.backendexample.task.interfaces.http.controller;

import java.util.UUID;

import com.example.backendexample.task.application.query.FindTaskQuery;
import com.example.backendexample.task.application.result.TaskResult;
import com.example.backendexample.task.application.service.TaskService;
import com.example.backendexample.task.domain.exception.InvalidTaskTitleException;
import com.example.backendexample.task.interfaces.http.converter.TaskHttpConverter;
import com.example.backendexample.task.interfaces.http.request.CreateTaskRequest;
import com.example.backendexample.task.interfaces.http.response.TaskResponse;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@RestController
@RequestMapping("/tasks")
public class TaskController {
    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<TaskResponse> create(@RequestBody CreateTaskRequest request) {
        TaskResult task = service.create(TaskHttpConverter.toCommand(request));
        var location = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}").buildAndExpand(task.id()).toUri();
        return ResponseEntity.created(location).body(TaskHttpConverter.toResponse(task));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> find(@PathVariable UUID id) {
        return ResponseEntity.of(service.find(new FindTaskQuery(id)).map(TaskHttpConverter::toResponse));
    }

    @ExceptionHandler(InvalidTaskTitleException.class)
    public ProblemDetail invalidTask(InvalidTaskTitleException error) {
        return ProblemDetail.forStatusAndDetail(BAD_REQUEST, error.getMessage());
    }
}
