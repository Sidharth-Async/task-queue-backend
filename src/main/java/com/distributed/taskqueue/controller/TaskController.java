package com.distributed.taskqueue.controller;

import com.distributed.taskqueue.dto.taskDTO;
import com.distributed.taskqueue.model.Task;
import com.distributed.taskqueue.service.TaskService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping()
    public ResponseEntity<Task> enqueue(@RequestBody taskDTO.TaskRequest taskRequest) {
        Task savedTask = taskService.enqueue(taskRequest.payload());
        return ResponseEntity.ok(savedTask);
    }

    @GetMapping("/next")
    public ResponseEntity<Task> getNextTask() {
        return taskService.fetchNextTask()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<Task> complete(@PathVariable UUID id) {
        taskService.completeTask(id);
        return ResponseEntity.accepted().build();
    }
}

