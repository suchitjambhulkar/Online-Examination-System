package com.exam.onlineexamination.service;

import com.exam.onlineexamination.dto.AdminDtos.*;
import org.springframework.data.domain.Pageable;

public interface ReportService {
    PageResponse<StudentResponse> students(String search, Pageable pageable);
    PageResponse<ResultResponse> results(String search, Pageable pageable);
    Statistics statistics();
}
