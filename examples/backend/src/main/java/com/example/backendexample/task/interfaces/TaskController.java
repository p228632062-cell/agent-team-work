package com.example.backendexample.task.interfaces;

import java.util.UUID;

import com.example.backendexample.task.application.TaskService;
import com.example.backendexample.task.domain.Task;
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
        Task task = service.create(request.title());
        var location = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}").buildAndExpand(task.id()).toUri();
        return ResponseEntity.created(location).body(TaskResponse.from(task));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> find(@PathVariable UUID id) {
        return ResponseEntity.of(service.findById(id).map(TaskResponse::from));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail invalidTask(IllegalArgumentException error) {
        return ProblemDetail.forStatusAndDetail(BAD_REQUEST, error.getMessage());
    }

    public record CreateTaskRequest(String title) {
    }

    public record TaskResponse(UUID id, String title) {
        static TaskResponse from(Task task) {
            return new TaskResponse(task.id(), task.title());
        }
    }
}
