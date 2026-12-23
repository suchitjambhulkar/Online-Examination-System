package com.exam.onlineexamination.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "exams")
@Getter
@Setter
public class Exam {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String title;
    @Column(length = 2000) private String description;
    @Column(nullable = false) private Instant startDate;
    @Column(nullable = false) private Instant endDate;
    @Column(nullable = false) private int durationMinutes;
    @Column(nullable = false) private int totalMarks;
    @Column(nullable = false) private int passingMarks;
    @Column(nullable = false) private boolean active;
    @OneToMany(mappedBy = "exam", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Question> questions = new ArrayList<>();
}
