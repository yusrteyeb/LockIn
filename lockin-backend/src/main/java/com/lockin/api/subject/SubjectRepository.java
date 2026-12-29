package com.lockin.api.subject;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubjectRepository extends JpaRepository<Subject, Long> {

    List<Subject> findAllByUserIdOrderByNameAsc(Long userId);

    Optional<Subject> findByIdAndUserId(Long id, Long userId);
}
