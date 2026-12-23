package com.exam.onlineexamination.repository;

import com.exam.onlineexamination.entity.Question;
import com.exam.onlineexamination.dto.AdminDtos.ExamStats;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findByExamIdOrderById(Long examId);
}
