package com.re.javawebservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.re.javawebservice.dto.request.JobRequest;
import com.re.javawebservice.dto.response.JobResponse;
import com.re.javawebservice.security.CustomUserDetails;
import com.re.javawebservice.service.JobService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(JobController.class)
@AutoConfigureMockMvc(addFilters = false) // Disable security filters for simple controller testing
public class JobControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JobService jobService;

    @Autowired
    private ObjectMapper objectMapper;

    private JobResponse jobResponse;
    private CustomUserDetails userDetails;

    @BeforeEach
    void setUp() {
        jobResponse = JobResponse.builder()
                .id(1L)
                .title("Java Developer")
                .description("Backend position")
                .isOpen(true)
                .build();
                
        userDetails = new CustomUserDetails(
                1L,
                "employer@test.com",
                "password",
                List.of(() -> "ROLE_EMPLOYER"),
                true
        );
    }

    @Test
    void testSearchJobs() throws Exception {
        Page<JobResponse> page = new PageImpl<>(List.of(jobResponse));
        when(jobService.searchJobs(any(), any())).thenReturn(page);

        mockMvc.perform(get("/api/v1/jobs")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Java Developer"));
    }

    @Test
    void testGetJobById() throws Exception {
        when(jobService.getJobById(1L)).thenReturn(jobResponse);

        mockMvc.perform(get("/api/v1/jobs/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java Developer"));
    }

    @Test
    void testCreateJob() throws Exception {
        JobRequest request = JobRequest.builder()
                .title("Java Developer")
                .description("Backend position")
                .build();

        when(jobService.createJob(any(JobRequest.class), anyString())).thenReturn(jobResponse);

        mockMvc.perform(post("/api/v1/jobs")
                .with(user(userDetails))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java Developer"));
    }

    @Test
    void testUpdateJob() throws Exception {
        JobRequest request = JobRequest.builder()
                .title("Java Developer Updated")
                .description("Backend position Updated")
                .build();

        JobResponse updatedResponse = JobResponse.builder()
                .id(1L)
                .title("Java Developer Updated")
                .build();

        when(jobService.updateJob(eq(1L), any(JobRequest.class), anyString())).thenReturn(updatedResponse);

        mockMvc.perform(put("/api/v1/jobs/1")
                .with(user(userDetails))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java Developer Updated"));
    }

    @Test
    void testDeleteJob() throws Exception {
        mockMvc.perform(delete("/api/v1/jobs/1")
                .with(user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Job deleted successfully"));
                
        verify(jobService, times(1)).deleteJob(1L, "employer@test.com");
    }
}
