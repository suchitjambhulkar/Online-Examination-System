package com.exam.onlineexamination.dto;

import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;

public final class StudentDtos {
    public record ExamInfo(Long id, String title, String description, Instant startDate, Instant endDate,
            int durationMinutes, int totalMarks, int passingMarks) {}
    public record OptionView(Long id, String text) {}
    public record QuestionView(Long id, String text, int marks, List<OptionView> options, Long selectedOptionId) {}
    public record AttemptView(Long attemptId, String title, long remainingSeconds, List<QuestionView> questions) {}
    public record AnswerRequest(@NotNull Long questionId, @NotNull Long optionId) {}
    public record ResultView(Long id, String examTitle, int obtainedMarks, int totalMarks, double percentage,
            boolean passed, Instant submittedAt) {}
}
