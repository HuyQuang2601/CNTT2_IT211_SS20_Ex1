package btvn.ex1.config;

import btvn.ex1.entity.Employee;
import btvn.ex1.entity.Role;
import btvn.ex1.repository.EmployeeRepository;
import btvn.ex1.repository.RoleRepository;
import java.util.LinkedHashSet;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner seedDefaultEmployees(
            RoleRepository roleRepository,
            EmployeeRepository employeeRepository,
            PasswordEncoder passwordEncoder
    ) {
        return arguments -> {
            Role adminRole = findOrCreateRole(roleRepository, "ROLE_ADMIN");
            Role userRole = findOrCreateRole(roleRepository, "ROLE_USER");

            if (employeeRepository.findByUsername("admin").isEmpty()) {
                List<Role> roles = List.of(adminRole, userRole);
                Employee admin = new Employee(
                        "admin",
                        passwordEncoder.encode("admin123"),
                        true,
                        new LinkedHashSet<>(roles)
                );
                employeeRepository.save(admin);
            }
        };
    }

    private Role findOrCreateRole(RoleRepository roleRepository, String name) {
        return roleRepository.findByName(name)
                .orElseGet(() -> roleRepository.save(new Role(name)));
    }
}
