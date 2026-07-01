package com.re.javawebservice.service.impl;

import com.re.javawebservice.dto.request.UpdateApplicationStatusRequest;
import com.re.javawebservice.dto.response.ApplicationResponse;
import com.re.javawebservice.entity.Application;
import com.re.javawebservice.entity.ApplicationStatus;
import com.re.javawebservice.entity.Job;
import com.re.javawebservice.entity.User;
import com.re.javawebservice.repository.ApplicationRepository;
import com.re.javawebservice.repository.JobRepository;
import com.re.javawebservice.repository.UserRepository;
import com.re.javawebservice.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    // ====== FR-07: Candidate apply ======

    @Override
    public ApplicationResponse applyJob(Long jobId, String cvUrl, String candidateEmail) {
        User candidate = userRepository.findByEmail(candidateEmail)
                .orElseThrow(() -> new RuntimeException("Candidate not found"));

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found with id: " + jobId));

        if (!job.getIsOpen()) {
            throw new RuntimeException("This job is no longer accepting applications");
        }

        if (applicationRepository.existsByCandidateIdAndJobId(candidate.getId(), jobId)) {
            throw new RuntimeException("You have already applied for this job");
        }

        Application application = Application.builder()
                .candidate(candidate)
                .job(job)
                .cvUrl(cvUrl)
                .status(ApplicationStatus.PENDING)
                .build();

        applicationRepository.save(application);
        return mapToApplicationResponse(application);
    }

    @Override
    public Page<ApplicationResponse> getMyApplications(String candidateEmail, Pageable pageable) {
        User candidate = userRepository.findByEmail(candidateEmail)
                .orElseThrow(() -> new RuntimeException("Candidate not found"));

        return applicationRepository.findByCandidateId(candidate.getId(), pageable)
                .map(this::mapToApplicationResponse);
    }

    // ====== FR-08: Employer manage ======

    @Override
    public Page<ApplicationResponse> getApplicationsByJob(Long jobId, String employerEmail, Pageable pageable) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found with id: " + jobId));

        if (!job.getEmployer().getEmail().equals(employerEmail)) {
            throw new RuntimeException("You are not authorized to view applications for this job");
        }

        return applicationRepository.findByJobId(jobId, pageable)
                .map(this::mapToApplicationResponse);
    }

    @Override
    public ApplicationResponse updateApplicationStatus(Long applicationId, UpdateApplicationStatusRequest request, String employerEmail) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found with id: " + applicationId));

        if (!application.getJob().getEmployer().getEmail().equals(employerEmail)) {
            throw new RuntimeException("You are not authorized to update this application");
        }

        application.setStatus(ApplicationStatus.valueOf(request.getStatus()));
        if (request.getEmployerFeedback() != null) {
            application.setEmployerFeedback(request.getEmployerFeedback());
        }

        applicationRepository.save(application);
        return mapToApplicationResponse(application);
    }

    // ====== Mapper ======

    private ApplicationResponse mapToApplicationResponse(Application application) {
        return ApplicationResponse.builder()
                .id(application.getId())
                .candidateName(application.getCandidate().getFullName())
                .candidateEmail(application.getCandidate().getEmail())
                .jobId(application.getJob().getId())
                .jobTitle(application.getJob().getTitle())
                .cvUrl(application.getCvUrl())
                .status(application.getStatus().name())
                .employerFeedback(application.getEmployerFeedback())
                .appliedAt(application.getAppliedAt())
                .build();
    }
}
