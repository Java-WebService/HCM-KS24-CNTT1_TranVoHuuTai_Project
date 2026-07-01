package com.re.javawebservice.service;

import com.re.javawebservice.dto.request.UpdateUserRequest;
import com.re.javawebservice.dto.response.UserResponse;
import com.re.javawebservice.entity.RoleName;
import com.re.javawebservice.entity.User;
import com.re.javawebservice.repository.UserRepository;
import com.re.javawebservice.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .email("test@gmail.com")
                .fullName("Test User")
                .phone("0123456789")
                .role(RoleName.ROLE_CANDIDATE)
                .isLocked(false)
                .build();
    }

    @Test
    void testGetAllUsers_WithoutKeyword() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<User> page = new PageImpl<>(List.of(user));
        
        when(userRepository.findAll(pageable)).thenReturn(page);
        
        Page<UserResponse> result = userService.getAllUsers(null, pageable);
        
        assertEquals(1, result.getTotalElements());
        assertEquals("Test User", result.getContent().get(0).getFullName());
        verify(userRepository, times(1)).findAll(pageable);
    }

    @Test
    void testGetUserById_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        
        UserResponse result = userService.getUserById(1L);
        
        assertNotNull(result);
        assertEquals("test@gmail.com", result.getEmail());
    }

    @Test
    void testGetUserById_NotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        
        RuntimeException exception = assertThrows(RuntimeException.class, () -> userService.getUserById(1L));
        assertEquals("User not found with id: 1", exception.getMessage());
    }

    @Test
    void testUpdateUser() {
        UpdateUserRequest request = UpdateUserRequest.builder()
                .fullName("Updated Name")
                .phone("9876543210")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        UserResponse result = userService.updateUser(1L, request);

        assertEquals("Updated Name", result.getFullName());
        assertEquals("9876543210", result.getPhone());
    }

    @Test
    void testLockUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        UserResponse result = userService.lockUser(1L);

        assertTrue(result.getIsLocked());
    }
}
