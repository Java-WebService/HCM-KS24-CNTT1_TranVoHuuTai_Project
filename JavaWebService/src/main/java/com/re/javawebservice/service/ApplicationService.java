package com.re.javawebservice.service;

import com.re.javawebservice.dto.request.UpdateApplicationStatusRequest;
import com.re.javawebservice.dto.response.ApplicationResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ApplicationService {
    // FR-07: Candidate apply
    ApplicationResponse applyJob(Long jobId, String cvUrl, String candidateEmail);
    Page<ApplicationResponse> getMyApplications(String candidateEmail, Pageable pageable);

    // FR-08: Employer manage
    Page<ApplicationResponse> getApplicationsByJob(Long jobId, String employerEmail, Pageable pageable);
    ApplicationResponse updateApplicationStatus(Long applicationId, UpdateApplicationStatusRequest request, String employerEmail);
}
