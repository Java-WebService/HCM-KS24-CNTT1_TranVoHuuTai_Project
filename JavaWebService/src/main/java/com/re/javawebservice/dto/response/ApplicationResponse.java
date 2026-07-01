package com.re.javawebservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ApplicationResponse {
    private Long id;
    private String candidateName;
    private String candidateEmail;
    private Long jobId;
    private String jobTitle;
    private String cvUrl;
    private String status;
    private String employerFeedback;
    private LocalDateTime appliedAt;
}
