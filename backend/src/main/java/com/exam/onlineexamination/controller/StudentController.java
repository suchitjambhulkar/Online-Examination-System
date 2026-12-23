package com.exam.onlineexamination.controller;

import com.exam.onlineexamination.dto.StudentDtos.*;
import com.exam.onlineexamination.service.StudentService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/student")
public class StudentController {
    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @GetMapping("/exams")
    public List<ExamInfo> exams() {
        return service.exams();
    }

    @GetMapping("/exams/{id}")
    public ExamInfo exam(@PathVariable Long id) {
        return service.exam(id);
    }

    @PostMapping("/exams/{id}/start")
    public AttemptView start(@PathVariable Long id, Principal user) {
        return service.start(id, user.getName());
    }

    @PostMapping("/attempts/{id}/answers")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void answer(@PathVariable Long id, @Valid @RequestBody AnswerRequest request, Principal user) {
        service.answer(id, request, user.getName());
    }

    @PostMapping("/attempts/{id}/submit")
    public ResultView submit(@PathVariable Long id, Principal user) {
        return service.submit(id, user.getName());
    }

    @GetMapping("/results")
    public List<ResultView> results(Principal user) {
        return service.results(user.getName());
    }

    @GetMapping("/results/{id}")
    public ResultView result(@PathVariable Long id, Principal user) {
        return service.result(id, user.getName());
    }
}
