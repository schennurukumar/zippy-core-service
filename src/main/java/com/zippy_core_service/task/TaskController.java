package com.zippy_core_service.task;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    public TaskResponse createTask(@RequestBody CreateTaskRequest request) {
        return taskService.createTask(request);
    }

    @GetMapping
    public List<TaskResponse> getOpenTasks() {
        return taskService.getOpenTasks();
    }

    @GetMapping("/nearby")
    public List<TaskResponse> getNearbyTasks() {
        return taskService.getOpenTasks();
    }

    @GetMapping("/my")
    public List<TaskResponse> getMyTasks() {
        return taskService.getMyTasks();
    }

    @PutMapping("/{id}/accept")
    public TaskResponse acceptTask(@PathVariable Long id) {
        return taskService.acceptTask(id);
    }

    @PutMapping("/{id}/complete")
    public TaskResponse completeTask(@PathVariable Long id) {
        return taskService.completeTask(id);
    }
}