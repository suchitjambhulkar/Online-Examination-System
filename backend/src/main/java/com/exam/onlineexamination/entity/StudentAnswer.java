package com.exam.onlineexamination.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "student_answers", uniqueConstraints = @UniqueConstraint(columnNames = {"attempt_id", "question_id"}))
@Getter
@Setter
public class StudentAnswer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(nullable = false) private ExamAttempt attempt;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(nullable = false) private Question question;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(nullable = false) private Option selectedOption;
}
