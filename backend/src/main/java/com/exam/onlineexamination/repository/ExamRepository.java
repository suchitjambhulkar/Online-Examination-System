package com.exam.onlineexamination.repository;

import com.exam.onlineexamination.entity.Exam;
import com.exam.onlineexamination.dto.AdminDtos.ExamStats;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;

public interface ExamRepository extends JpaRepository<Exam, Long> {
    Page<Exam> findByTitleContainingIgnoreCase(String title, Pageable pageable);
    java.util.List<Exam> findByActiveTrueAndEndDateAfterOrderByStartDate(java.time.Instant now);
}
