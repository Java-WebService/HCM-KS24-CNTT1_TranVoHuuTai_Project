package com.re.javawebservice.service;

import com.re.javawebservice.dto.request.JobRequest;
import com.re.javawebservice.dto.response.JobResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface JobService {
    // FR-06: Employer
    JobResponse createJob(JobRequest request, String employerEmail);
    JobResponse updateJob(Long id, JobRequest request, String employerEmail);
    void deleteJob(Long id, String employerEmail);
    Page<JobResponse> getMyJobs(String employerEmail, Pageable pageable);

    // FR-07: Public search
    Page<JobResponse> searchJobs(String keyword, Pageable pageable);
    JobResponse getJobById(Long id);

    // FR-05: Admin
    Page<JobResponse> getAllJobs(Pageable pageable);
    JobResponse toggleJobStatus(Long id);
}
