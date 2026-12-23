package com.exam.onlineexamination.controller;

import com.exam.onlineexamination.dto.AdminDtos.*;
import com.exam.onlineexamination.service.*;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final ExamService exams;
    private final ReportService reports;

    public AdminController(ExamService exams, ReportService reports) {
        this.exams = exams;
        this.reports = reports;
    }

    @GetMapping("/exams")
    public PageResponse<ExamResponse> list(@RequestParam(defaultValue = "") String search, Pageable pageable) {
        return exams.list(search, pageable);
    }

    @GetMapping("/exams/{id}")
    public ExamResponse get(@PathVariable Long id) {
        return exams.get(id);
    }

    @PostMapping("/exams")
    @ResponseStatus(HttpStatus.CREATED)
    public ExamResponse create(@Valid @RequestBody ExamRequest request) {
        return exams.create(request);
    }

    @PutMapping("/exams/{id}")
    public ExamResponse update(@PathVariable Long id, @Valid @RequestBody ExamRequest request) {
        return exams.update(id, request);
    }

    @DeleteMapping("/exams/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        exams.delete(id);
    }

    @GetMapping("/exams/{examId}/questions")
    public List<QuestionResponse> questions(@PathVariable Long examId) {
        return exams.questions(examId);
    }

    @PostMapping("/exams/{examId}/questions")
    @ResponseStatus(HttpStatus.CREATED)
    public QuestionResponse addQuestion(@PathVariable Long examId, @Valid @RequestBody QuestionRequest request) {
        return exams.addQuestion(examId, request);
    }

    @PutMapping("/questions/{id}")
    public QuestionResponse updateQuestion(@PathVariable Long id, @Valid @RequestBody QuestionRequest request) {
        return exams.updateQuestion(id, request);
    }

    @DeleteMapping("/questions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteQuestion(@PathVariable Long id) {
        exams.deleteQuestion(id);
    }

    @GetMapping("/students")
    public PageResponse<StudentResponse> students(@RequestParam(defaultValue = "") String search, Pageable pageable) {
        return reports.students(search, pageable);
    }

    @GetMapping("/results")
    public PageResponse<ResultResponse> results(@RequestParam(defaultValue = "") String search, Pageable pageable) {
        return reports.results(search, pageable);
    }

    @GetMapping("/statistics")
    public Statistics statistics() {
        return reports.statistics();
    }
}
