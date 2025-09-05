package org.example.todoapi;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/tasks")
public class TaskController {
    @Autowired
    private TaskService taskService;

    // Создание задачи
    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody TaskRequest taskRequest) {
        Task task = new Task();
        task.setTitle(taskRequest.getTitle());
        task.setDescription(taskRequest.getDescription());
        task.setCompleted(taskRequest.getCompleted() != null ? taskRequest.getCompleted() : false);

        Task savedTask = taskService.createTask(task);
        TaskResponse response = convertToResponse(savedTask);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Получение списка задач
    @GetMapping
    public ResponseEntity<List<TaskResponse>> getAllTasks(
            @RequestParam(required = false) Boolean completed) {

        List<Task> tasks = taskService.getAllTasks(completed);
        List<TaskResponse> responses = tasks.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    // Получение конкретной задачи
    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(@PathVariable Long id) {
        Optional<Task> task = taskService.getTaskById(id);

        return task.map(value -> ResponseEntity.ok(convertToResponse(value)))
                .orElse(ResponseEntity.notFound().build());
    }

    // Обновление задачи
    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest taskRequest) {

        Task taskDetails = new Task();
        taskDetails.setTitle(taskRequest.getTitle());
        taskDetails.setDescription(taskRequest.getDescription());
        taskDetails.setCompleted(taskRequest.getCompleted());

        Optional<Task> updatedTask = taskService.updateTask(id, taskDetails);

        return updatedTask.map(task -> ResponseEntity.ok(convertToResponse(task)))
                .orElse(ResponseEntity.notFound().build());
    }

    // Удаление задачи
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        boolean deleted = taskService.deleteTask(id);

        if (deleted) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Вспомогательный метод для преобразования Task в TaskResponse
    private TaskResponse convertToResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getCompleted(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}
