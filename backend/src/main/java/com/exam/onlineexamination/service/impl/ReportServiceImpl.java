package com.exam.onlineexamination.service.impl;

import com.exam.onlineexamination.dto.AdminDtos.*;
import com.exam.onlineexamination.entity.Result;
import com.exam.onlineexamination.repository.*;
import com.exam.onlineexamination.service.ReportService;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {
    private final UserRepository users;
    private final ExamRepository exams;
    private final ResultRepository results;

    public ReportServiceImpl(UserRepository users, ExamRepository exams, ResultRepository results) {
        this.users = users;
        this.exams = exams;
        this.results = results;
    }

    public PageResponse<StudentResponse> students(String search, Pageable pageable) {
        return PageResponse.of(users.findByRoleNameAndNameContainingIgnoreCase("STUDENT", search, pageable)
                .map(u -> new StudentResponse(u.getId(), u.getName(), u.getEmail())));
    }

    public PageResponse<ResultResponse> results(String search, Pageable pageable) {
        return PageResponse.of(results.findByAttemptExamTitleContainingIgnoreCase(search, pageable)
                .map(this::toResponse));
    }

    public Statistics statistics() {
        return new Statistics(exams.count(), users.countByRoleName("STUDENT"), results.count(),
                results.statsByExam());
    }

    private ResultResponse toResponse(Result r) {
        var attempt = r.getAttempt();
        return new ResultResponse(r.getId(), attempt.getStudent().getName(), attempt.getStudent().getEmail(),
                attempt.getExam().getTitle(), r.getObtainedMarks(), attempt.getExam().getTotalMarks(),
                r.getPercentage(), r.isPassed(), attempt.getSubmittedAt());
    }
}
