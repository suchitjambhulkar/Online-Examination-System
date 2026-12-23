package com.exam.onlineexamination.repository;

import com.exam.onlineexamination.entity.StudentAnswer;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentAnswerRepository extends JpaRepository<StudentAnswer, Long> {

    java.util.List<StudentAnswer> findByAttemptId(Long attemptId);
    java.util.Optional<StudentAnswer> findByAttemptIdAndQuestionId(Long attemptId, Long questionId);
}
