package btvn.ex1.dto;

import java.util.List;

public record EmployeeProfileResponse(
        Long id,
        String username,
        boolean active,
        List<String> roles
) {
}
