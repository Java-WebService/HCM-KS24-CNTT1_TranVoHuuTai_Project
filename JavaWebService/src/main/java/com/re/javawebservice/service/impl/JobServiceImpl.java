package com.re.javawebservice.service.impl;

import com.re.javawebservice.dto.request.JobRequest;
import com.re.javawebservice.dto.response.JobResponse;
import com.re.javawebservice.entity.Job;
import com.re.javawebservice.entity.User;
import com.re.javawebservice.repository.JobRepository;
import com.re.javawebservice.repository.UserRepository;
import com.re.javawebservice.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    // ====== FR-06: Employer ======

    @Override
    public JobResponse createJob(JobRequest request, String employerEmail) {
        User employer = userRepository.findByEmail(employerEmail)
                .orElseThrow(() -> new RuntimeException("Employer not found"));

        Job job = Job.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .location(request.getLocation())
                .salary(request.getSalary())
                .isOpen(true)
                .employer(employer)
                .build();

        jobRepository.save(job);
        return mapToJobResponse(job);
    }

    @Override
    public JobResponse updateJob(Long id, JobRequest request, String employerEmail) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found with id: " + id));

        if (!job.getEmployer().getEmail().equals(employerEmail)) {
            throw new RuntimeException("You are not authorized to update this job");
        }

        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setLocation(request.getLocation());
        job.setSalary(request.getSalary());

        jobRepository.save(job);
        return mapToJobResponse(job);
    }

    @Override
    public void deleteJob(Long id, String employerEmail) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found with id: " + id));

        if (!job.getEmployer().getEmail().equals(employerEmail)) {
            throw new RuntimeException("You are not authorized to delete this job");
        }

        jobRepository.delete(job);
    }

    @Override
    public Page<JobResponse> getMyJobs(String employerEmail, Pageable pageable) {
        User employer = userRepository.findByEmail(employerEmail)
                .orElseThrow(() -> new RuntimeException("Employer not found"));

        return jobRepository.findByEmployerId(employer.getId(), pageable)
                .map(this::mapToJobResponse);
    }

    // ====== FR-07: Public search ======

    @Override
    public Page<JobResponse> searchJobs(String keyword, Pageable pageable) {
        if (keyword != null && !keyword.isBlank()) {
            return jobRepository.findByTitleContainingIgnoreCaseAndIsOpenTrue(keyword, pageable)
                    .map(this::mapToJobResponse);
        }
        return jobRepository.findByIsOpenTrue(pageable)
                .map(this::mapToJobResponse);
    }

    @Override
    public JobResponse getJobById(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found with id: " + id));
        return mapToJobResponse(job);
    }

    // ====== FR-05: Admin ======

    @Override
    public Page<JobResponse> getAllJobs(Pageable pageable) {
        return jobRepository.findAll(pageable).map(this::mapToJobResponse);
    }

    @Override
    public JobResponse toggleJobStatus(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found with id: " + id));
        job.setIsOpen(!job.getIsOpen());
        jobRepository.save(job);
        return mapToJobResponse(job);
    }

    // ====== Mapper ======

    private JobResponse mapToJobResponse(Job job) {
        return JobResponse.builder()
                .id(job.getId())
                .title(job.getTitle())
                .description(job.getDescription())
                .location(job.getLocation())
                .salary(job.getSalary())
                .isOpen(job.getIsOpen())
                .employerName(job.getEmployer().getFullName())
                .employerEmail(job.getEmployer().getEmail())
                .createdAt(job.getCreatedAt())
                .updatedAt(job.getUpdatedAt())
                .build();
    }
}
