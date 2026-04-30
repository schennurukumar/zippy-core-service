package com.zippy_core_service.task;

import com.zippy_core_service.assignment.AssignmentStatus;
import com.zippy_core_service.assignment.TaskAssignment;
import com.zippy_core_service.assignment.TaskAssignmentRepository;
import com.zippy_core_service.user.Role;
import com.zippy_core_service.user.User;
import com.zippy_core_service.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TaskAssignmentRepository assignmentRepository;

    public TaskResponse createTask(CreateTaskRequest request) {

        User currentUser = getCurrentUser();

        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .price(request.getPrice())
                .customer(currentUser)
                .status(TaskStatus.OPEN)
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .address(request.getAddress())
                .scheduledTime(request.getScheduledTime())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return toResponse(taskRepository.save(task));
    }

    public List<TaskResponse> getOpenTasks() {
        return taskRepository.findByStatus(TaskStatus.OPEN)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<TaskResponse> getMyTasks() {
        User currentUser = getCurrentUser();

        return taskRepository.findByCustomer(currentUser)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public TaskResponse acceptTask(Long taskId) {

        User helper = getCurrentUser();

        if (helper.getRole() != Role.HELPER) {
            throw new RuntimeException("Only helpers can accept tasks");
        }

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if (task.getStatus() != TaskStatus.OPEN) {
            throw new RuntimeException("Task is not open");
        }

        task.setStatus(TaskStatus.ASSIGNED);
        task.setUpdatedAt(LocalDateTime.now());

        TaskAssignment assignment = TaskAssignment.builder()
                .task(task)
                .helper(helper)
                .status(AssignmentStatus.ACCEPTED)
                .assignedAt(LocalDateTime.now())
                .build();

        assignmentRepository.save(assignment);
        taskRepository.save(task);

        return toResponse(task);
    }

    public TaskResponse completeTask(Long taskId) {

        User currentUser = getCurrentUser();

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        TaskAssignment assignment = assignmentRepository.findByTask(task)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        boolean isCustomer = task.getCustomer().getId().equals(currentUser.getId());
        boolean isHelper = assignment.getHelper().getId().equals(currentUser.getId());

        if (!isCustomer && !isHelper) {
            throw new RuntimeException("You are not allowed to complete this task");
        }

        task.setStatus(TaskStatus.COMPLETED);
        task.setUpdatedAt(LocalDateTime.now());

        assignment.setStatus(AssignmentStatus.COMPLETED);

        assignmentRepository.save(assignment);
        taskRepository.save(task);

        return toResponse(task);
    }

    private User getCurrentUser() {
        Object principal = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        if (principal instanceof User user) {
            return user;
        }

        throw new RuntimeException("Unauthorized");
    }

    private TaskResponse toResponse(Task task) {
        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .price(task.getPrice())
                .status(task.getStatus().name())
                .customerId(task.getCustomer().getId())
                .latitude(task.getLatitude())
                .longitude(task.getLongitude())
                .address(task.getAddress())
                .build();
    }
}