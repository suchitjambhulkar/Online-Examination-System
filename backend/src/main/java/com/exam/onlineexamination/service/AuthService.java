package com.exam.onlineexamination.service;

import com.exam.onlineexamination.dto.AuthDtos.*;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}
