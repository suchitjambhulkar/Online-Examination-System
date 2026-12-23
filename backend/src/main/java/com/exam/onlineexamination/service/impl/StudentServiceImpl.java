package com.exam.onlineexamination.service.impl;

import com.exam.onlineexamination.dto.StudentDtos.*;
import com.exam.onlineexamination.entity.*;
import com.exam.onlineexamination.repository.*;
import com.exam.onlineexamination.service.StudentService;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class StudentServiceImpl implements StudentService {
    private final UserRepository users;
    private final ExamRepository exams;
    private final QuestionRepository questions;
    private final ExamAttemptRepository attempts;
    private final StudentAnswerRepository answers;
    private final ResultRepository results;

    public StudentServiceImpl(UserRepository users, ExamRepository exams, QuestionRepository questions,
            ExamAttemptRepository attempts, StudentAnswerRepository answers, ResultRepository results) {
        this.users = users;
        this.exams = exams;
        this.questions = questions;
        this.attempts = attempts;
        this.answers = answers;
        this.results = results;
    }

    public List<ExamInfo> exams() {
        return exams.findByActiveTrueAndEndDateAfterOrderByStartDate(Instant.now()).stream().map(this::info).toList();
    }

    public ExamInfo exam(Long id) {
        return info(activeExam(id));
    }

    public AttemptView start(Long examId, String email) {
        User student = student(email);
        ExamAttempt attempt = attempts.findByStudentIdAndExamId(student.getId(), examId).orElse(null);
        if (attempt == null) {
            Exam exam = activeExam(examId);
            Instant now = Instant.now();
            if (now.isBefore(exam.getStartDate()) || !now.isBefore(exam.getEndDate())) {
                throw error(HttpStatus.CONFLICT, "Exam is not open");
            }
            attempt = new ExamAttempt();
            attempt.setStudent(student);
            attempt.setExam(exam);
            attempt.setStartedAt(now);
            Instant limit = now.plus(Duration.ofMinutes(exam.getDurationMinutes()));
            attempt.setExpiresAt(limit.isBefore(exam.getEndDate()) ? limit : exam.getEndDate());
            attempts.save(attempt);
        }
        ensureOpen(attempt);
        Map<Long, Long> selected = new HashMap<>();
        answers.findByAttemptId(attempt.getId())
                .forEach(a -> selected.put(a.getQuestion().getId(), a.getSelectedOption().getId()));
        List<QuestionView> views = questions.findByExamIdOrderById(examId).stream()
                .map(q -> new QuestionView(q.getId(), q.getText(), q.getMarks(),
                        q.getOptions().stream().sorted(Comparator.comparing(Option::getId))
                                .map(o -> new OptionView(o.getId(), o.getText())).toList(),
                        selected.get(q.getId())))
                .toList();
        long remaining = Duration.between(Instant.now(), attempt.getExpiresAt()).toSeconds();
        return new AttemptView(attempt.getId(), attempt.getExam().getTitle(), remaining, views);
    }

    public void answer(Long attemptId, AnswerRequest request, String email) {
        ExamAttempt attempt = owned(attemptId, email);
        ensureOpen(attempt);
        Question question = questions.findById(request.questionId())
                .filter(q -> q.getExam().getId().equals(attempt.getExam().getId()))
                .orElseThrow(() -> error(HttpStatus.BAD_REQUEST, "Question is not in this exam"));
        Option option = question.getOptions().stream().filter(o -> o.getId().equals(request.optionId())).findFirst()
                .orElseThrow(() -> error(HttpStatus.BAD_REQUEST, "Option is not in this question"));
        StudentAnswer answer = answers.findByAttemptIdAndQuestionId(attemptId, question.getId())
                .orElseGet(StudentAnswer::new);
        answer.setAttempt(attempt);
        answer.setQuestion(question);
        answer.setSelectedOption(option);
        answers.save(answer);
    }

    public ResultView submit(Long attemptId, String email) {
        ExamAttempt attempt = owned(attemptId, email);
        if (attempt.getSubmittedAt() != null) {
            throw error(HttpStatus.CONFLICT, "Exam already submitted");
        }
        return view(evaluate(attempt));
    }

    @Scheduled(fixedDelay = 30000)
    public void submitExpired() {
        attempts.findBySubmittedAtIsNullAndExpiresAtBefore(Instant.now()).forEach(a ->
                attempts.lockById(a.getId()).filter(x -> x.getSubmittedAt() == null).ifPresent(this::evaluate));
    }

    public List<ResultView> results(String email) {
        return results.findByAttemptStudentIdOrderByIdDesc(student(email).getId()).stream().map(this::view).toList();
    }

    public ResultView result(Long id, String email) {
        return results.findById(id)
                .filter(r -> r.getAttempt().getStudent().getEmail().equals(email))
                .map(this::view)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Result not found"));
    }

    private Result evaluate(ExamAttempt attempt) {
        Instant now = Instant.now();
        attempt.setSubmittedAt(now.isBefore(attempt.getExpiresAt()) ? now : attempt.getExpiresAt());
        int obtained = answers.findByAttemptId(attempt.getId()).stream()
                .filter(a -> a.getSelectedOption().isCorrect())
                .mapToInt(a -> a.getQuestion().getMarks()).sum();
        Exam exam = attempt.getExam();
        Result result = new Result();
        result.setAttempt(attempt);
        result.setObtainedMarks(obtained);
        result.setPercentage(Math.round(obtained * 10000.0 / exam.getTotalMarks()) / 100.0);
        result.setPassed(obtained >= exam.getPassingMarks());
        return results.save(result);
    }

    private void ensureOpen(ExamAttempt attempt) {
        if (attempt.getSubmittedAt() != null || !Instant.now().isBefore(attempt.getExpiresAt())) {
            throw error(HttpStatus.CONFLICT, "Exam is already submitted or time has expired");
        }
    }

    private ExamAttempt owned(Long id, String email) {
        return attempts.lockById(id).filter(a -> a.getStudent().getEmail().equals(email))
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Attempt not found"));
    }

    private Exam activeExam(Long id) {
        return exams.findById(id).filter(Exam::isActive)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Exam not found"));
    }

    private User student(String email) {
        return users.findByEmail(email).orElseThrow(() -> error(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private ResponseStatusException error(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }

    private ExamInfo info(Exam e) {
        return new ExamInfo(e.getId(), e.getTitle(), e.getDescription(), e.getStartDate(), e.getEndDate(),
                e.getDurationMinutes(), e.getTotalMarks(), e.getPassingMarks());
    }

    private ResultView view(Result r) {
        ExamAttempt a = r.getAttempt();
        return new ResultView(r.getId(), a.getExam().getTitle(), r.getObtainedMarks(), a.getExam().getTotalMarks(),
                r.getPercentage(), r.isPassed(), a.getSubmittedAt());
    }
}
