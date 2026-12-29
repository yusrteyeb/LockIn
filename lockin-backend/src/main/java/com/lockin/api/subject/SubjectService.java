package com.lockin.api.subject;

import com.lockin.api.common.NotFoundException;
import com.lockin.api.planning.PlanningEventRepository;
import com.lockin.api.subject.dto.SubjectDto;
import com.lockin.api.subject.dto.SubjectRequest;
import com.lockin.api.task.TaskRepository;
import com.lockin.api.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class SubjectService {

    private final SubjectRepository subjectRepository;
    private final TaskRepository taskRepository;
    private final PlanningEventRepository eventRepository;
    private final UserRepository userRepository;

    public SubjectService(SubjectRepository subjectRepository, TaskRepository taskRepository,
                          PlanningEventRepository eventRepository, UserRepository userRepository) {
        this.subjectRepository = subjectRepository;
        this.taskRepository = taskRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<SubjectDto> list(Long userId) {
        return subjectRepository.findAllByUserIdOrderByNameAsc(userId).stream()
                .map(SubjectDto::from)
                .toList();
    }

    public SubjectDto create(Long userId, SubjectRequest request) {
        Subject subject = new Subject(userRepository.getReferenceById(userId));
        apply(subject, request);
        return SubjectDto.from(subjectRepository.save(subject));
    }

    public SubjectDto update(Long userId, Long id, SubjectRequest request) {
        Subject subject = findOwned(userId, id);
        apply(subject, request);
        return SubjectDto.from(subject);
    }

    /** Deletes the subject; its tasks and events are kept without a subject. */
    public void delete(Long userId, Long id) {
        Subject subject = findOwned(userId, id);
        taskRepository.clearSubject(id);
        eventRepository.clearSubject(id);
        subjectRepository.delete(subject);
    }

    /** Returns the subject, or null when id is null. Fails if it belongs to another user. */
    public Subject findOwnedOrNull(Long userId, Long id) {
        return id == null ? null : findOwned(userId, id);
    }

    private Subject findOwned(Long userId, Long id) {
        return subjectRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Subject not found"));
    }

    private void apply(Subject subject, SubjectRequest request) {
        subject.setName(request.name().trim());
        subject.setColorHex(request.colorHex().toUpperCase());
    }
}
