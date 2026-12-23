package com.exam.onlineexamination.service;

import com.exam.onlineexamination.dto.StudentDtos.*;
import java.util.List;

public interface StudentService {
    List<ExamInfo> exams();
    ExamInfo exam(Long id);
    AttemptView start(Long examId, String email);
    void answer(Long attemptId, AnswerRequest request, String email);
    ResultView submit(Long attemptId, String email);
    List<ResultView> results(String email);
    ResultView result(Long id, String email);
}
