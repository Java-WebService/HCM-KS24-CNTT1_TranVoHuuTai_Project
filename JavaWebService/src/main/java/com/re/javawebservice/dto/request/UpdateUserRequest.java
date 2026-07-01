package com.re.javawebservice.dto.request;

import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpdateUserRequest {
    private String fullName;
    private String phone;

    @Pattern(regexp = "^(ROLE_ADMIN|ROLE_EMPLOYER|ROLE_CANDIDATE)$", message = "Invalid role")
    private String role;

    private Boolean isLocked;
}
