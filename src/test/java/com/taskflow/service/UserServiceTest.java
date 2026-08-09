package com.taskflow.service;

import com.taskflow.entity.User;
import com.taskflow.exception.ConflictException;
import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void registerUser_shouldCreateUser() {
        when(userRepository.existsByUsername("john")).thenReturn(false);
        when(userRepository.existsByEmail("john@test.com")).thenReturn(false);

        User user = User.builder()
                .username("john")
                .email("john@test.com")
                .password("encoded")
                .role(User.Role.USER)
                .build();

        when(userRepository.save(any())).thenReturn(user);

        User result = userService.registerUser("john", "john@test.com", "123456");

        assertEquals("john", result.getUsername());
        assertEquals(User.Role.USER, result.getRole());
        verify(userRepository).save(any());
    }

    @Test
    void registerUser_shouldThrowConflict_whenUsernameExists() {
        when(userRepository.existsByUsername("john")).thenReturn(true);

        assertThrows(ConflictException.class,
                () -> userService.registerUser("john", "john@test.com", "123456"));
    }

    @Test
    void getUserById_shouldThrowNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> userService.getUserById(99L));
    }
}