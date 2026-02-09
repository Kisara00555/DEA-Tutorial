package com.nsbm.config;

import com.nsbm.entity.Role;
import com.nsbm.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    @Override
    public void run(String... args) throws Exception {
        // Create default roles if they don't exist
        if (!roleRepository.existsByName("ADMIN")) {
            roleRepository.save(Role.builder()
                    .name("ADMIN")
                    .description("Administrator role with full permissions")
                    .build());
        }

        if (!roleRepository.existsByName("STUDENT")) {
            roleRepository.save(Role.builder()
                    .name("STUDENT")
                    .description("Student role with limited permissions")
                    .build());
        }

        if (!roleRepository.existsByName("TEACHER")) {
            roleRepository.save(Role.builder()
                    .name("TEACHER")
                    .description("Teacher role with view permissions")
                    .build());
        }
    }
}
