package com.re.javawebservice.service;

import com.re.javawebservice.dto.request.UpdateUserRequest;
import com.re.javawebservice.dto.response.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {
    Page<UserResponse> getAllUsers(String keyword, Pageable pageable);
    UserResponse getUserById(Long id);
    UserResponse updateUser(Long id, UpdateUserRequest request);
    void deleteUser(Long id);
    UserResponse lockUser(Long id);
}
