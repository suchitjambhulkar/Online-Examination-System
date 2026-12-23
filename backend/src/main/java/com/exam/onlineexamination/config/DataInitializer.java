package com.exam.onlineexamination.config;

import com.exam.onlineexamination.entity.Role;
import com.exam.onlineexamination.entity.User;
import com.exam.onlineexamination.repository.RoleRepository;
import com.exam.onlineexamination.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner seed(RoleRepository roles, UserRepository users, PasswordEncoder encoder,
                                  @Value("${app.admin.email}") String email,
                                  @Value("${app.admin.password}") String password) {
        return args -> {
            Role admin = role(roles, "ADMIN");
            role(roles, "STUDENT");
            if (!users.existsByEmail(email.toLowerCase())) {
                User user = new User();
                user.setName("Administrator");
                user.setEmail(email.toLowerCase());
                user.setPassword(encoder.encode(password));
                user.setRole(admin);
                users.save(user);
            }
        };
    }

    private Role role(RoleRepository roles, String name) {
        return roles.findByName(name).orElseGet(() -> {
            Role role = new Role();
            role.setName(name);
            return roles.save(role);
        });
    }
}
