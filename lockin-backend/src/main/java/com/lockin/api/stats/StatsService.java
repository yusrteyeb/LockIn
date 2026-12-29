package com.lockin.api.stats;

import com.lockin.api.focus.FocusSession;
import com.lockin.api.focus.FocusSessionRepository;
import com.lockin.api.focus.SessionType;
import com.lockin.api.stats.dto.BreakdownItem;
import com.lockin.api.stats.dto.OverviewResponse;
import com.lockin.api.stats.dto.StatsResponse;
import com.lockin.api.stats.dto.SubjectProgress;
import com.lockin.api.subject.Subject;
import com.lockin.api.subject.SubjectRepository;
import com.lockin.api.task.Task;
import com.lockin.api.task.TaskRepository;
import com.lockin.api.task.TaskStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class StatsService {

    private static final int HOME_SUBJECTS = 3;

    private final FocusSessionRepository sessionRepository;
    private final TaskRepository taskRepository;
    private final SubjectRepository subjectRepository;

    public StatsService(FocusSessionRepository sessionRepository, TaskRepository taskRepository,
                        SubjectRepository subjectRepository) {
        this.sessionRepository = sessionRepository;
        this.taskRepository = taskRepository;
        this.subjectRepository = subjectRepository;
    }

    /** Statistics for the current day/week/month, optionally limited to one subject. */
    public StatsResponse stats(Long userId, StatsRange range, Long subjectId) {
        LocalDate today = LocalDate.now();
        LocalDate from = range.start(today);
        LocalDate to = range.end(today);
        LocalDateTime start = from.atStartOfDay();
        LocalDateTime end = to.plusDays(1).atStartOfDay();

        List<FocusSession> allSessions = sessionsBetween(userId, start, end).stream()
                .filter(s -> subjectId == null || subjectId.equals(subjectIdOf(s.getTask())))
                .toList();
        List<FocusSession> focusSessions = allSessions.stream()
                .filter(s -> s.getType() == SessionType.FOCUS)
                .toList();

        List<String> labels = range.labels(today);
        int[] secondsPerBucket = new int[labels.size()];
        int totalSeconds = 0;
        for (FocusSession session : focusSessions) {
            secondsPerBucket[range.bucketOf(session.getStartedAt(), today)] += session.getActualSeconds();
            totalSeconds += session.getActualSeconds();
        }
        List<BreakdownItem> breakdown = new ArrayList<>();
        for (int i = 0; i < labels.size(); i++) {
            breakdown.add(new BreakdownItem(labels.get(i), secondsPerBucket[i] / 60));
        }

        int rounds = (int) focusSessions.stream().filter(FocusSession::isCompletedFocus).count();
        int distractions = allSessions.stream().mapToInt(FocusSession::getDistractions).sum();
        int tasksCompleted = (int) taskRepository
                .findAllByUserIdAndCompletedAtGreaterThanEqualAndCompletedAtLessThan(userId, start, end)
                .stream()
                .filter(t -> t.getStatus() == TaskStatus.DONE)
                .filter(t -> subjectId == null || subjectId.equals(subjectIdOf(t)))
                .count();
        int days = (int) ChronoUnit.DAYS.between(from, to) + 1;

        return new StatsResponse(range, from, to, days, rounds, totalSeconds / 60,
                tasksCompleted, distractions, breakdown);
    }

    /** Home screen data: weekly progress of the 3 busiest subjects + today's focus. */
    public OverviewResponse overview(Long userId) {
        LocalDate today = LocalDate.now();
        LocalDateTime weekStart = StatsRange.WEEK.start(today).atStartOfDay();
        LocalDateTime weekEnd = StatsRange.WEEK.end(today).plusDays(1).atStartOfDay();
        List<Task> tasks = taskRepository.findAllByUserId(userId);

        List<SubjectProgress> progress = subjectRepository.findAllByUserIdOrderByNameAsc(userId).stream()
                .map(subject -> progressOf(subject, tasks, weekStart, weekEnd))
                .filter(p -> p.totalTasks() > 0)
                .sorted(Comparator.comparingInt(SubjectProgress::totalTasks).reversed())
                .limit(HOME_SUBJECTS)
                .toList();

        List<FocusSession> todayFocus = sessionsBetween(userId, today.atStartOfDay(),
                today.plusDays(1).atStartOfDay()).stream()
                .filter(s -> s.getType() == SessionType.FOCUS)
                .toList();
        int todayRounds = (int) todayFocus.stream().filter(FocusSession::isCompletedFocus).count();
        int todayMinutes = todayFocus.stream().mapToInt(FocusSession::getActualSeconds).sum() / 60;

        return new OverviewResponse(progress, todayRounds, todayMinutes);
    }

    private SubjectProgress progressOf(Subject subject, List<Task> tasks,
                                       LocalDateTime weekStart, LocalDateTime weekEnd) {
        int open = 0;
        int doneThisWeek = 0;
        for (Task task : tasks) {
            if (!Objects.equals(subject.getId(), subjectIdOf(task))) {
                continue;
            }
            if (task.getStatus() != TaskStatus.DONE) {
                open++;
            } else if (isBetween(task.getCompletedAt(), weekStart, weekEnd)) {
                doneThisWeek++;
            }
        }
        int total = open + doneThisWeek;
        int percent = total == 0 ? 0 : doneThisWeek * 100 / total;
        return new SubjectProgress(subject.getId(), subject.getName(), subject.getColorHex(),
                doneThisWeek, total, percent);
    }

    private List<FocusSession> sessionsBetween(Long userId, LocalDateTime start, LocalDateTime end) {
        return sessionRepository
                .findAllByUserIdAndStartedAtGreaterThanEqualAndStartedAtLessThanOrderByStartedAtAsc(
                        userId, start, end);
    }

    private static Long subjectIdOf(Task task) {
        return task == null || task.getSubject() == null ? null : task.getSubject().getId();
    }

    private static boolean isBetween(LocalDateTime time, LocalDateTime start, LocalDateTime end) {
        return time != null && !time.isBefore(start) && time.isBefore(end);
    }
}
