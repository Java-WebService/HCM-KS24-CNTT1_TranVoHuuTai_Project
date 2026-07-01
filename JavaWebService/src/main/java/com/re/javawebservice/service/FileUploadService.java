package com.re.javawebservice.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileUploadService {
    String uploadCV(MultipartFile file);
}
