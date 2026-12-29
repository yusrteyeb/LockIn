package com.lockin.api.task;

import com.lockin.api.common.NotFoundException;
import com.lockin.api.focus.FocusSessionRepository;
import com.lockin.api.subject.SubjectService;
import com.lockin.api.task.dto.TaskDto;
import com.lockin.api.task.dto.TaskRequest;
import com.lockin.api.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class TaskService {

    /** Open tasks first, then by due date (no date last), then highest priority, then newest. */
    private static final Comparator<Task> DISPLAY_ORDER = Comparator
            .comparing((Task t) -> t.getStatus() == TaskStatus.DONE)
            .thenComparing(Task::getDueDate, Comparator.nullsLast(Comparator.<LocalDate>naturalOrder()))
            .thenComparing(t -> t.getPriority().ordinal(), Comparator.reverseOrder())
            .thenComparing(Task::getCreatedAt, Comparator.reverseOrder());

    private final TaskRepository taskRepository;
    private final FocusSessionRepository sessionRepository;
    private final SubjectService subjectService;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, FocusSessionRepository sessionRepository,
                       SubjectService subjectService, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.sessionRepository = sessionRepository;
        this.subjectService = subjectService;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<TaskDto> list(Long userId, TaskStatus status, Long subjectId) {
        return taskRepository.search(userId, status, subjectId).stream()
                .sorted(DISPLAY_ORDER)
                .map(TaskDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public TaskDto get(Long userId, Long id) {
        return TaskDto.from(findOwned(userId, id));
    }

    public TaskDto create(Long userId, TaskRequest request) {
        Task task = new Task(userRepository.getReferenceById(userId));
        apply(userId, task, request);
        return TaskDto.from(taskRepository.save(task));
    }

    public TaskDto update(Long userId, Long id, TaskRequest request) {
        Task task = findOwned(userId, id);
        apply(userId, task, request);
        return TaskDto.from(task);
    }

    public TaskDto changeStatus(Long userId, Long id, TaskStatus status) {
        Task task = findOwned(userId, id);
        task.changeStatus(status);
        return TaskDto.from(task);
    }

    /** Deletes the task; its focus sessions stay in the statistics. */
    public void delete(Long userId, Long id) {
        Task task = findOwned(userId, id);
        sessionRepository.clearTask(id);
        taskRepository.delete(task);
    }

    /** Returns the task, or null when id is null. Fails if it belongs to another user. */
    public Task findOwnedOrNull(Long userId, Long id) {
        return id == null ? null : findOwned(userId, id);
    }

    private Task findOwned(Long userId, Long id) {
        return taskRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Task not found"));
    }

    private void apply(Long userId, Task task, TaskRequest request) {
        task.setTitle(request.title().trim());
        task.setDescription(request.description() == null ? null : request.description().trim());
        task.setSubject(subjectService.findOwnedOrNull(userId, request.subjectId()));
        task.setPriority(request.priority());
        task.setDueDate(request.dueDate());
        task.setEstimatedPomodoros(request.estimatedPomodoros());
    }
}
