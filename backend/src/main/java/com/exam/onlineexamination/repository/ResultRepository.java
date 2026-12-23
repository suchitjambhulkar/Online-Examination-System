package com.exam.onlineexamination.repository;

import com.exam.onlineexamination.entity.Result;
import com.exam.onlineexamination.dto.AdminDtos.ExamStats;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;

public interface ResultRepository extends JpaRepository<Result, Long> {
    @EntityGraph(attributePaths = {"attempt", "attempt.student", "attempt.exam"})
    Page<Result> findByAttemptExamTitleContainingIgnoreCase(String title, Pageable pageable);

    @Query("""
            select new com.exam.onlineexamination.dto.AdminDtos$ExamStats(
                e.id, e.title, count(r), sum(case when r.passed = true then 1 else 0 end), avg(r.percentage))
            from Result r join r.attempt a join a.exam e
            group by e.id, e.title
            """)
    List<ExamStats> statsByExam();
    java.util.List<Result> findByAttemptStudentIdOrderByIdDesc(Long studentId);
}
