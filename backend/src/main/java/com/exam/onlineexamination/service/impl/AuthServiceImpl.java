package com.exam.onlineexamination.service.impl;

import com.exam.onlineexamination.dto.AuthDtos.*;
import com.exam.onlineexamination.entity.User;
import com.exam.onlineexamination.repository.RoleRepository;
import com.exam.onlineexamination.repository.UserRepository;
import com.exam.onlineexamination.security.JwtService;
import com.exam.onlineexamination.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthServiceImpl implements AuthService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthServiceImpl(UserRepository users, RoleRepository roles, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.roles = roles;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }
        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPassword(encoder.encode(request.password()));
        user.setRole(roles.findByName("STUDENT").orElseThrow());
        return respond(users.save(user));
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        User user = users.findByEmail(request.email().toLowerCase())
                .filter(u -> encoder.matches(request.password(), u.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        return respond(user);
    }

    private AuthResponse respond(User user) {
        return new AuthResponse(jwt.generate(user.getEmail()), user.getName(), user.getRole().getName());
    }
}
