package com.taskflow.service;

import com.taskflow.entity.User;
import com.taskflow.exception.ConflictException;
import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    // ==================== Публичный доступ ====================

    public User registerUser(String username, String email, String password) {
        if (userRepository.existsByUsername(username)) {
            throw ConflictException.alreadyExists("User", "username", username);
        }
        if (userRepository.existsByEmail(email)) {
            throw ConflictException.alreadyExists("User", "email", email);
        }

        User user = User.builder()
                .username(username)
                .email(email)
                .password(password)
                .role(User.Role.USER)
                .build();

        return userRepository.save(user);
    }

    // ==================== Доступно всем авторизованным ====================

    public List<User> searchUsers(String keyword) {
        List<User> byUsername = userRepository.findByUsernameContainingIgnoreCase(keyword);
        List<User> byEmail = userRepository.findByEmailContainingIgnoreCase(keyword);
        byUsername.addAll(byEmail);
        return byUsername.stream().distinct().toList();
    }

    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> ResourceNotFoundException.byField("User", username));
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> ResourceNotFoundException.byField("User", email));
    }

    public User getUserForLogin(String login) {
        return login.contains("@") ? getUserByEmail(login) : getUserByUsername(login);
    }

    // ==================== MANAGER, ADMIN ====================

    public List<User> getUsersByRole(User.Role role) {
        return userRepository.findByRole(role);
    }

    public List<User> getRecentlyRegisteredUsers() {
        return userRepository.findTop10ByOrderByCreatedAtDesc();
    }

    public List<User> getUsersCreatedAfter(LocalDateTime date) {
        return userRepository.findByCreatedAtAfter(date);
    }

    // ==================== ADMIN ====================

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.byId("User", id));
    }

    public List<User> getUsersByRoleAndCreatedAfter(User.Role role, LocalDateTime date) {
        return userRepository.findByRoleAndCreatedAtAfter(role, date);
    }

    public User updateUser(Long id, String username, String email, User.Role role) {
        User user = getUserById(id);
        user.setUsername(username);
        user.setEmail(email);
        user.setRole(role);
        return userRepository.save(user);
    }

    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw ResourceNotFoundException.byId("User", id);
        }
        userRepository.deleteById(id);
    }
}