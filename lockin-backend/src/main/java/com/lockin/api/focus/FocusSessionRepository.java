package com.lockin.api.focus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface FocusSessionRepository extends JpaRepository<FocusSession, Long> {

    /** Sessions that started in [from, to). */
    List<FocusSession> findAllByUserIdAndStartedAtGreaterThanEqualAndStartedAtLessThanOrderByStartedAtAsc(
            Long userId, LocalDateTime from, LocalDateTime to);

    /** Keeps the session history when its task is deleted. */
    @Modifying
    @Query("update FocusSession s set s.task = null where s.task.id = :taskId")
    void clearTask(@Param("taskId") Long taskId);
}
