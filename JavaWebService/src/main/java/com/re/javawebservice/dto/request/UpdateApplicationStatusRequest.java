package com.re.javawebservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpdateApplicationStatusRequest {

    @NotBlank(message = "Status is required")
    @Pattern(regexp = "^(PENDING|REVIEWING|INTERVIEWING|ACCEPTED|REJECTED)$", message = "Invalid status")
    private String status;

    private String employerFeedback;
}
