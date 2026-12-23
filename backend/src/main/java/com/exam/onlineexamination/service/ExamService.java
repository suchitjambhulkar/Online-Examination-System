package com.exam.onlineexamination.service;

import com.exam.onlineexamination.dto.AdminDtos.*;
import java.util.List;
import org.springframework.data.domain.Pageable;

public interface ExamService {
    PageResponse<ExamResponse> list(String search, Pageable pageable);
    ExamResponse get(Long id);
    ExamResponse create(ExamRequest request);
    ExamResponse update(Long id, ExamRequest request);
    void delete(Long id);
    List<QuestionResponse> questions(Long examId);
    QuestionResponse addQuestion(Long examId, QuestionRequest request);
    QuestionResponse updateQuestion(Long id, QuestionRequest request);
    void deleteQuestion(Long id);
}
