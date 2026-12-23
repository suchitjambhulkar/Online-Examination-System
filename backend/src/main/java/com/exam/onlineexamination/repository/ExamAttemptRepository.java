package com.exam.onlineexamination.repository;

import com.exam.onlineexamination.entity.ExamAttempt;
import com.exam.onlineexamination.dto.AdminDtos.ExamStats;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;

public interface ExamAttemptRepository extends JpaRepository<ExamAttempt, Long> {
    boolean existsByExamId(Long examId);
    java.util.Optional<ExamAttempt> findByStudentIdAndExamId(Long studentId, Long examId);
    java.util.List<ExamAttempt> findBySubmittedAtIsNullAndExpiresAtBefore(java.time.Instant now);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from ExamAttempt a where a.id = :id")
    java.util.Optional<ExamAttempt> lockById(Long id);
}
