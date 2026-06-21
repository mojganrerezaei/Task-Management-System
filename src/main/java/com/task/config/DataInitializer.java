package com.task.config;


import com.task.domain.entity.Role;
import com.task.domain.entity.User;
import com.task.domain.enums.RoleType;
import com.task.repository.RoleRepository;
import com.task.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    @Override
    public void run(String... args) {
        // 1. Create Roles if not exist
        Role adminRole = roleRepository.findByName(RoleType.ROLE_ADMIN)
                .orElseGet(() -> roleRepository.save(
                        Role.builder()
                                .name(RoleType.ROLE_ADMIN)
                                .build()
                ));
        Role userRole = roleRepository.findByName(RoleType.ROLE_USER)
                .orElseGet(() -> roleRepository.save(
                        Role.builder()
                                .name(RoleType.ROLE_USER)
                                .build()
                ));
        // 2. Create Admin User if not exists
        if (userRepository.findByUsername("admin").isEmpty()) {

            User admin = User.builder()
                    .username("admin")
                    .email("admin@system.local")
                    .password(passwordEncoder.encode("admin123"))
                    .enabled(true)
                    .role(adminRole)
                    .build();
            userRepository.save(admin);
        }
    }
}
