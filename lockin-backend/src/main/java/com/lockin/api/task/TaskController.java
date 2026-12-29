package com.lockin.api.task;

import com.lockin.api.config.AuthInterceptor;
import com.lockin.api.task.dto.StatusRequest;
import com.lockin.api.task.dto.TaskDto;
import com.lockin.api.task.dto.TaskRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public List<TaskDto> list(@RequestAttribute(AuthInterceptor.USER_ID) Long userId,
                              @RequestParam(required = false) TaskStatus status,
                              @RequestParam(required = false) Long subjectId) {
        return taskService.list(userId, status, subjectId);
    }

    @GetMapping("/{id}")
    public TaskDto get(@RequestAttribute(AuthInterceptor.USER_ID) Long userId, @PathVariable Long id) {
        return taskService.get(userId, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskDto create(@RequestAttribute(AuthInterceptor.USER_ID) Long userId,
                          @Valid @RequestBody TaskRequest request) {
        return taskService.create(userId, request);
    }

    @PutMapping("/{id}")
    public TaskDto update(@RequestAttribute(AuthInterceptor.USER_ID) Long userId,
                          @PathVariable Long id,
                          @Valid @RequestBody TaskRequest request) {
        return taskService.update(userId, id, request);
    }

    @PatchMapping("/{id}/status")
    public TaskDto changeStatus(@RequestAttribute(AuthInterceptor.USER_ID) Long userId,
                                @PathVariable Long id,
                                @Valid @RequestBody StatusRequest request) {
        return taskService.changeStatus(userId, id, request.status());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@RequestAttribute(AuthInterceptor.USER_ID) Long userId, @PathVariable Long id) {
        taskService.delete(userId, id);
    }
}
