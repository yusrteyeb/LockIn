package com.lockin.api.planning;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PlanningEventRepository extends JpaRepository<PlanningEvent, Long> {

    Optional<PlanningEvent> findByIdAndUserId(Long id, Long userId);

    List<PlanningEvent> findAllByUserIdAndDateBetweenOrderByDateAscStartTimeAsc(
            Long userId, LocalDate from, LocalDate to);

    /** Keeps the events when their subject is deleted. */
    @Modifying
    @Query("update PlanningEvent e set e.subject = null where e.subject.id = :subjectId")
    void clearSubject(@Param("subjectId") Long subjectId);
}
