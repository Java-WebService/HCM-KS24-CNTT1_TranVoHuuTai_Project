package com.re.javawebservice.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.re.javawebservice.service.FileUploadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileUploadServiceImpl implements FileUploadService {

    private final Cloudinary cloudinary;

    @Override
    public String uploadCV(MultipartFile file) {
        // Validate file type
        String contentType = file.getContentType();
        if (contentType == null || !contentType.equals("application/pdf")) {
            throw new RuntimeException("Only PDF files are allowed for CV upload");
        }

        try {
            Map uploadResult = cloudinary.uploader().upload(file.getBytes(),
                    ObjectUtils.asMap(
                            "resource_type", "auto",
                            "folder", "cv_uploads",
                            "public_id", "cv_" + System.currentTimeMillis()
                    ));

            String url = uploadResult.get("secure_url").toString();
            log.info("CV uploaded successfully: {}", url);
            return url;
        } catch (IOException e) {
            log.error("Failed to upload CV: {}", e.getMessage());
            throw new RuntimeException("Failed to upload CV file: " + e.getMessage());
        }
    }
}
