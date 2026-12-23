package com.exam.onlineexamination.dto;

import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Page;

public final class AdminDtos {
    public record ExamRequest(@NotBlank @Size(max = 255) String title, @Size(max = 2000) String description,
            @NotNull Instant startDate, @NotNull Instant endDate, @Min(1) int durationMinutes,
            @Min(1) int totalMarks, @Min(0) int passingMarks, boolean active) {}
    public record ExamResponse(Long id, String title, String description, Instant startDate, Instant endDate,
            int durationMinutes, int totalMarks, int passingMarks, boolean active) {}
    public record QuestionRequest(@NotBlank @Size(max = 2000) String text, @Min(1) int marks,
            @NotNull @Size(min = 4, max = 4) List<@NotBlank @Size(max = 1000) String> options,
            @NotNull @Min(0) @Max(3) Integer correctOption) {}
    public record QuestionResponse(Long id, String text, int marks, List<String> options, int correctOption) {}
    public record StudentResponse(Long id, String name, String email) {}
    public record ResultResponse(Long id, String studentName, String studentEmail, String examTitle,
            int obtainedMarks, int totalMarks, double percentage, boolean passed, Instant submittedAt) {}
    public record ExamStats(Long examId, String title, Long attempts, Long passed, Double averagePercentage) {}
    public record Statistics(long exams, long students, long results, List<ExamStats> examPerformance) {}
    public record PageResponse<T>(List<T> content, int page, int totalPages, long totalElements) {
        public static <T> PageResponse<T> of(Page<T> p) {
            return new PageResponse<>(p.getContent(), p.getNumber(), p.getTotalPages(), p.getTotalElements());
        }
    }
}
