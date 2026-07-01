package com.re.javawebservice;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.re.javawebservice.entity.RoleName;
import com.re.javawebservice.entity.User;
import com.re.javawebservice.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Profile("dev")
@org.springframework.stereotype.Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        // Only seed if DB is empty
        if (userRepository.count() > 0) {
            log.info("Database already has users, skipping seeding.");
            return;
        }

        log.info("Seeding database with sample data...");

        String encodedPassword = passwordEncoder.encode("123456");
        log.info("BCrypt hash for '123456': {}", encodedPassword);

        // Admin
        userRepository.save(User.builder()
                .email("admin@gmail.com")
                .password(encodedPassword)
                .fullName("Quản trị viên")
                .phone("0123456789")
                .role(RoleName.ROLE_ADMIN)
                .isLocked(false)
                .build());

        // Employer 1
        userRepository.save(User.builder()
                .email("employer1@gmail.com")
                .password(encodedPassword)
                .fullName("Công ty TNHH Phần mềm FPT")
                .phone("0987654321")
                .role(RoleName.ROLE_EMPLOYER)
                .isLocked(false)
                .build());

        // Employer 2
        userRepository.save(User.builder()
                .email("employer2@gmail.com")
                .password(encodedPassword)
                .fullName("Công ty CP VNG")
                .phone("0912345678")
                .role(RoleName.ROLE_EMPLOYER)
                .isLocked(false)
                .build());

        // Candidate 1
        userRepository.save(User.builder()
                .email("candidate1@gmail.com")
                .password(encodedPassword)
                .fullName("Nguyễn Văn A")
                .phone("0933111222")
                .role(RoleName.ROLE_CANDIDATE)
                .isLocked(false)
                .build());

        // Candidate 2
        userRepository.save(User.builder()
                .email("candidate2@gmail.com")
                .password(encodedPassword)
                .fullName("Trần Thị B")
                .phone("0944333444")
                .role(RoleName.ROLE_CANDIDATE)
                .isLocked(false)
                .build());

        log.info("Database seeded successfully with 5 users. Password for all: 123456");
    }
}
