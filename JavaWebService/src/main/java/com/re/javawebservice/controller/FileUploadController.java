package com.re.javawebservice.controller;

import com.re.javawebservice.service.FileUploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
public class FileUploadController {

    private final FileUploadService fileUploadService;

    @PostMapping("/upload-cv")
    @PreAuthorize("hasAuthority('ROLE_CANDIDATE')")
    public ResponseEntity<Map<String, String>> uploadCV(@RequestParam("file") MultipartFile file) {
        String url = fileUploadService.uploadCV(file);
        return ResponseEntity.ok(Map.of(
                "message", "CV uploaded successfully",
                "url", url
        ));
    }
}
