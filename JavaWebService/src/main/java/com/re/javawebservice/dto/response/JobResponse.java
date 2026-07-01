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
public class JobResponse {
    private Long id;
    private String title;
    private String description;
    private String location;
    private String salary;
    private Boolean isOpen;
    private String employerName;
    private String employerEmail;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
