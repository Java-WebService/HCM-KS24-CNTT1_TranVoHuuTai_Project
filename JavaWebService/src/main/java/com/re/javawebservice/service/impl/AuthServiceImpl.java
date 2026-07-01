package com.re.javawebservice.service.impl;

import com.re.javawebservice.dto.request.LoginRequest;
import com.re.javawebservice.dto.request.RefreshTokenRequest;
import com.re.javawebservice.dto.request.RegisterRequest;
import com.re.javawebservice.dto.response.MessageResponse;
import com.re.javawebservice.dto.response.TokenResponse;
import com.re.javawebservice.entity.RoleName;
import com.re.javawebservice.entity.User;
import com.re.javawebservice.repository.UserRepository;
import com.re.javawebservice.security.jwt.JwtProvider;
import com.re.javawebservice.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtProvider jwtProvider;
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public MessageResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Error: Email is already in use!");
        }

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .role(RoleName.valueOf(request.getRole()))
                .isLocked(false)
                .build();

        userRepository.save(user);

        return MessageResponse.builder().message("User registered successfully!").build();
    }

    @Override
    public TokenResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String accessToken = jwtProvider.generateAccessToken(user.getEmail());
        String refreshToken = jwtProvider.generateRefreshToken(user.getEmail());

        return TokenResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole().name())
                .tokenType("Bearer")
                .build();
    }

    @Override
    public TokenResponse refreshToken(RefreshTokenRequest request) {
        String requestRefreshToken = request.getRefreshToken();

        // Validate the refresh token
        if (!jwtProvider.validateToken(requestRefreshToken)) {
            throw new RuntimeException("Refresh token is invalid!");
        }

        // Check if refresh token is blacklisted (gracefully handle Redis being down)
        try {
            String isBlacklisted = stringRedisTemplate.opsForValue().get("blacklist_token:" + requestRefreshToken);
            if (isBlacklisted != null) {
                throw new RuntimeException("Refresh token is blacklisted!");
            }
        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().contains("blacklisted")) {
                throw e;
            }
            // Redis is down, skip blacklist check
        }

        String email = jwtProvider.getEmailFromToken(requestRefreshToken);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Generate new tokens
        String newAccessToken = jwtProvider.generateAccessToken(user.getEmail());
        String newRefreshToken = jwtProvider.generateRefreshToken(user.getEmail());

        // Blacklist the old refresh token (gracefully handle Redis being down)
        try {
            Date expirationDate = jwtProvider.getExpirationDateFromToken(requestRefreshToken);
            long timeToLive = expirationDate.getTime() - System.currentTimeMillis();
            if (timeToLive > 0) {
                stringRedisTemplate.opsForValue().set("blacklist_token:" + requestRefreshToken, "true", timeToLive, TimeUnit.MILLISECONDS);
            }
        } catch (Exception redisEx) {
            // Redis is down, skip blacklisting
        }

        return TokenResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole().name())
                .tokenType("Bearer")
                .build();
    }

    @Override
    public MessageResponse logout(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        if (token != null && jwtProvider.validateToken(token)) {
            try {
                Date expirationDate = jwtProvider.getExpirationDateFromToken(token);
                long timeToLive = expirationDate.getTime() - System.currentTimeMillis();
                
                if (timeToLive > 0) {
                    // Blacklist the token in Redis
                    stringRedisTemplate.opsForValue().set("blacklist_token:" + token, "true", timeToLive, TimeUnit.MILLISECONDS);
                }
            } catch (Exception redisEx) {
                // Redis is down, skip blacklisting - token will expire naturally
            }
        }
        
        return MessageResponse.builder().message("User logged out successfully!").build();
    }
    @Override
    public MessageResponse changePassword(String email, com.re.javawebservice.dto.request.ChangePasswordRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new RuntimeException("Old password is incorrect!");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        return MessageResponse.builder().message("Password changed successfully!").build();
    }

    @Override
    public MessageResponse forgotPassword(com.re.javawebservice.dto.request.ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found with email: " + request.getEmail()));

        // Generate a random temporary password
        String newPassword = java.util.UUID.randomUUID().toString().substring(0, 8);
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        // In a real application, send this password via email.
        return MessageResponse.builder().message("Password reset successful. Your new password is: " + newPassword).build();
    }
}
