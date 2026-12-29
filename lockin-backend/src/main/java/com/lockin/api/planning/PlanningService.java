package com.lockin.api.planning;

import com.lockin.api.common.BadRequestException;
import com.lockin.api.common.NotFoundException;
import com.lockin.api.planning.dto.EventDto;
import com.lockin.api.planning.dto.EventRequest;
import com.lockin.api.subject.SubjectService;
import com.lockin.api.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class PlanningService {

    private static final int MAX_RANGE_DAYS = 62;

    private final PlanningEventRepository eventRepository;
    private final SubjectService subjectService;
    private final UserRepository userRepository;

    public PlanningService(PlanningEventRepository eventRepository, SubjectService subjectService,
                           UserRepository userRepository) {
        this.eventRepository = eventRepository;
        this.subjectService = subjectService;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<EventDto> list(Long userId, LocalDate from, LocalDate to) {
        if (to.isBefore(from)) {
            throw new BadRequestException("'to' must not be before 'from'");
        }
        if (from.plusDays(MAX_RANGE_DAYS).isBefore(to)) {
            throw new BadRequestException("Date range too large (max " + MAX_RANGE_DAYS + " days)");
        }
        return eventRepository.findAllByUserIdAndDateBetweenOrderByDateAscStartTimeAsc(userId, from, to)
                .stream()
                .map(EventDto::from)
                .toList();
    }

    public EventDto create(Long userId, EventRequest request) {
        PlanningEvent event = new PlanningEvent(userRepository.getReferenceById(userId));
        apply(userId, event, request);
        return EventDto.from(eventRepository.save(event));
    }

    public EventDto update(Long userId, Long id, EventRequest request) {
        PlanningEvent event = findOwned(userId, id);
        apply(userId, event, request);
        return EventDto.from(event);
    }

    public void delete(Long userId, Long id) {
        eventRepository.delete(findOwned(userId, id));
    }

    private PlanningEvent findOwned(Long userId, Long id) {
        return eventRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Event not found"));
    }

    private void apply(Long userId, PlanningEvent event, EventRequest request) {
        if (!request.endTime().isAfter(request.startTime())) {
            throw new BadRequestException("endTime must be after startTime");
        }
        event.setTitle(request.title().trim());
        event.setType(request.type());
        event.setSubject(subjectService.findOwnedOrNull(userId, request.subjectId()));
        event.setDate(request.date());
        event.setStartTime(request.startTime());
        event.setEndTime(request.endTime());
        event.setLocation(request.location() == null ? null : request.location().trim());
        event.setReminderMinutes(request.reminderMinutes());
    }
}
