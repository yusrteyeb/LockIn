package com.lockin.api.focus;

import com.lockin.api.common.BadRequestException;
import com.lockin.api.focus.dto.SessionDto;
import com.lockin.api.focus.dto.SessionRequest;
import com.lockin.api.task.Task;
import com.lockin.api.task.TaskService;
import com.lockin.api.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class FocusService {

    private final FocusSessionRepository sessionRepository;
    private final TaskService taskService;
    private final UserRepository userRepository;

    public FocusService(FocusSessionRepository sessionRepository, TaskService taskService,
                        UserRepository userRepository) {
        this.sessionRepository = sessionRepository;
        this.taskService = taskService;
        this.userRepository = userRepository;
    }

    /** Records a session. A completed focus round also counts on its task. */
    public SessionDto record(Long userId, SessionRequest request) {
        if (request.endedAt().isBefore(request.startedAt())) {
            throw new BadRequestException("endedAt must not be before startedAt");
        }
        Task task = taskService.findOwnedOrNull(userId, request.taskId());
        FocusSession session = new FocusSession(
                userRepository.getReferenceById(userId),
                task,
                request.type(),
                request.plannedMinutes(),
                request.actualSeconds(),
                request.completed(),
                request.distractions(),
                request.startedAt(),
                request.endedAt());

        if (task != null && session.isCompletedFocus()) {
            task.addCompletedPomodoro();
        }
        return SessionDto.from(sessionRepository.save(session));
    }

    @Transactional(readOnly = true)
    public List<SessionDto> history(Long userId, LocalDate from, LocalDate to) {
        if (to.isBefore(from)) {
            throw new BadRequestException("'to' must not be before 'from'");
        }
        return sessionRepository
                .findAllByUserIdAndStartedAtGreaterThanEqualAndStartedAtLessThanOrderByStartedAtAsc(
                        userId, from.atStartOfDay(), to.plusDays(1).atStartOfDay())
                .stream()
                .map(SessionDto::from)
                .toList();
    }
}
