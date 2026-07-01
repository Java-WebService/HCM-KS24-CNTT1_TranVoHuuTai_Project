package com.re.javawebservice.service;

import com.re.javawebservice.dto.request.LoginRequest;
import com.re.javawebservice.dto.request.RefreshTokenRequest;
import com.re.javawebservice.dto.request.RegisterRequest;
import com.re.javawebservice.dto.response.MessageResponse;
import com.re.javawebservice.dto.response.TokenResponse;

public interface AuthService {
    MessageResponse register(RegisterRequest request);
    TokenResponse login(LoginRequest request);
    TokenResponse refreshToken(RefreshTokenRequest request);
    MessageResponse logout(String token);
    MessageResponse changePassword(String email, com.re.javawebservice.dto.request.ChangePasswordRequest request);
    MessageResponse forgotPassword(com.re.javawebservice.dto.request.ForgotPasswordRequest request);
}
