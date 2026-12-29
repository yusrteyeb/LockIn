package com.lockin.api.task;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {

    Optional<Task> findByIdAndUserId(Long id, Long userId);

    List<Task> findAllByUserId(Long userId);

    @Query("""
            select t from Task t
            where t.user.id = :userId
              and (:status is null or t.status = :status)
              and (:subjectId is null or t.subject.id = :subjectId)
            """)
    List<Task> search(@Param("userId") Long userId,
                      @Param("status") TaskStatus status,
                      @Param("subjectId") Long subjectId);

    List<Task> findAllByUserIdAndCompletedAtGreaterThanEqualAndCompletedAtLessThan(
            Long userId, LocalDateTime from, LocalDateTime to);

    /** Keeps the tasks when their subject is deleted. */
    @Modifying
    @Query("update Task t set t.subject = null where t.subject.id = :subjectId")
    void clearSubject(@Param("subjectId") Long subjectId);
}
