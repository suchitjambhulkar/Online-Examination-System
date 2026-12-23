package com.exam.onlineexamination.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "results")
@Getter
@Setter
public class Result {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(nullable = false, unique = true)
    private ExamAttempt attempt;
    @Column(nullable = false) private int obtainedMarks;
    @Column(nullable = false) private double percentage;
    @Column(nullable = false) private boolean passed;
}
