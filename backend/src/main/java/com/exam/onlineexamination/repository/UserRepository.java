package com.exam.onlineexamination.repository;

import com.exam.onlineexamination.entity.User;
import com.exam.onlineexamination.dto.AdminDtos.ExamStats;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    long countByRoleName(String role);
    Page<User> findByRoleNameAndNameContainingIgnoreCase(String role, String name, Pageable pageable);
}
