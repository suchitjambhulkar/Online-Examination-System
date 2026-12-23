package com.exam.onlineexamination.service.impl;

import com.exam.onlineexamination.dto.AdminDtos.*;
import com.exam.onlineexamination.entity.*;
import com.exam.onlineexamination.repository.*;
import com.exam.onlineexamination.service.ExamService;
import java.util.*;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class ExamServiceImpl implements ExamService {
    private final ExamRepository exams;
    private final QuestionRepository questions;
    private final ExamAttemptRepository attempts;

    public ExamServiceImpl(ExamRepository exams, QuestionRepository questions, ExamAttemptRepository attempts) {
        this.exams = exams;
        this.questions = questions;
        this.attempts = attempts;
    }

    public PageResponse<ExamResponse> list(String search, Pageable pageable) {
        return PageResponse.of(exams.findByTitleContainingIgnoreCase(search, pageable).map(this::toResponse));
    }

    public ExamResponse get(Long id) {
        return toResponse(exam(id));
    }

    public ExamResponse create(ExamRequest request) {
        validate(request, 0);
        return toResponse(exams.save(apply(new Exam(), request)));
    }

    public ExamResponse update(Long id, ExamRequest r) {
        Exam exam = exam(id);
        validate(r, marks(id));
        if (attempts.existsByExamId(id) && (r.totalMarks() != exam.getTotalMarks()
                || r.passingMarks() != exam.getPassingMarks() || r.durationMinutes() != exam.getDurationMinutes())) {
            throw error(HttpStatus.CONFLICT, "Marks and duration cannot change after students have started");
        }
        return toResponse(apply(exam, r));
    }

    public void delete(Long id) {
        Exam exam = exam(id);
        if (attempts.existsByExamId(id)) {
            throw error(HttpStatus.CONFLICT, "This exam has attempts. Deactivate it instead");
        }
        exams.delete(exam);
    }

    public List<QuestionResponse> questions(Long examId) {
        exam(examId);
        return questions.findByExamIdOrderById(examId).stream().map(this::toResponse).toList();
    }

    public QuestionResponse addQuestion(Long examId, QuestionRequest r) {
        Exam exam = exam(examId);
        ensureEditable(exam);
        ensureWithinTotal(exam, marks(examId) + r.marks());
        Question question = new Question();
        question.setExam(exam);
        for (int i = 0; i < 4; i++) {
            Option option = new Option();
            option.setQuestion(question);
            question.getOptions().add(option);
        }
        fill(question, question.getOptions(), r);
        return toResponse(questions.save(question));
    }

    public QuestionResponse updateQuestion(Long id, QuestionRequest r) {
        Question question = question(id);
        Exam exam = question.getExam();
        ensureEditable(exam);
        ensureWithinTotal(exam, marks(exam.getId()) - question.getMarks() + r.marks());
        fill(question, sorted(question), r);
        return toResponse(question);
    }

    public void deleteQuestion(Long id) {
        Question question = question(id);
        ensureEditable(question.getExam());
        questions.delete(question);
    }

    private void fill(Question question, List<Option> options, QuestionRequest r) {
        question.setText(r.text());
        question.setMarks(r.marks());
        for (int i = 0; i < 4; i++) {
            options.get(i).setText(r.options().get(i));
            options.get(i).setCorrect(i == r.correctOption());
        }
    }

    private void validate(ExamRequest r, int questionMarks) {
        if (!r.endDate().isAfter(r.startDate())) {
            throw error(HttpStatus.BAD_REQUEST, "End date must be after start date");
        }
        if (r.passingMarks() > r.totalMarks()) {
            throw error(HttpStatus.BAD_REQUEST, "Passing marks cannot exceed total marks");
        }
        if (questionMarks > r.totalMarks()) {
            throw error(HttpStatus.BAD_REQUEST, "Total marks are less than the question marks");
        }
        if (r.active() && questionMarks != r.totalMarks()) {
            throw error(HttpStatus.BAD_REQUEST, "To activate, question marks must equal total marks");
        }
    }

    private void ensureEditable(Exam exam) {
        if (exam.isActive() || attempts.existsByExamId(exam.getId())) {
            throw error(HttpStatus.CONFLICT, "Questions can change only while the exam is inactive and unattempted");
        }
    }

    private void ensureWithinTotal(Exam exam, int marks) {
        if (marks > exam.getTotalMarks()) {
            throw error(HttpStatus.BAD_REQUEST, "Question marks exceed the exam total");
        }
    }

    private int marks(Long examId) {
        return questions.findByExamIdOrderById(examId).stream().mapToInt(Question::getMarks).sum();
    }

    private Exam exam(Long id) {
        return exams.findById(id).orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Exam not found"));
    }

    private Question question(Long id) {
        return questions.findById(id).orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Question not found"));
    }

    private ResponseStatusException error(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }

    private Exam apply(Exam e, ExamRequest r) {
        e.setTitle(r.title());
        e.setDescription(r.description());
        e.setStartDate(r.startDate());
        e.setEndDate(r.endDate());
        e.setDurationMinutes(r.durationMinutes());
        e.setTotalMarks(r.totalMarks());
        e.setPassingMarks(r.passingMarks());
        e.setActive(r.active());
        return e;
    }

    private ExamResponse toResponse(Exam e) {
        return new ExamResponse(e.getId(), e.getTitle(), e.getDescription(), e.getStartDate(), e.getEndDate(),
                e.getDurationMinutes(), e.getTotalMarks(), e.getPassingMarks(), e.isActive());
    }

    private List<Option> sorted(Question q) {
        return q.getOptions().stream().sorted(Comparator.comparing(Option::getId)).toList();
    }

    private QuestionResponse toResponse(Question q) {
        List<Option> options = sorted(q);
        int correct = 0;
        for (int i = 0; i < options.size(); i++) {
            if (options.get(i).isCorrect()) correct = i;
        }
        return new QuestionResponse(q.getId(), q.getText(), q.getMarks(),
                options.stream().map(Option::getText).toList(), correct);
    }
}
