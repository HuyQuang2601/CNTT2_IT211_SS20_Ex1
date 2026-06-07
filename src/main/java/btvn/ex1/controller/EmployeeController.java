package btvn.ex1.controller;

import btvn.ex1.dto.EmployeeProfileResponse;
import btvn.ex1.entity.Employee;
import btvn.ex1.entity.Role;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    @GetMapping("/me")
    public ResponseEntity<EmployeeProfileResponse> me(Authentication authentication) {
        Employee employee = (Employee) authentication.getPrincipal();
        EmployeeProfileResponse response = new EmployeeProfileResponse(
                employee.getId(),
                employee.getUsername(),
                employee.isActive(),
                employee.getRoles().stream()
                        .map(Role::getName)
                        .toList()
        );
        return ResponseEntity.ok(response);
    }
}
