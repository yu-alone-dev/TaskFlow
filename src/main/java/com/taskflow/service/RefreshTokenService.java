package com.taskflow.service;

import com.taskflow.entity.RefreshToken;
import com.taskflow.entity.User;
import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserService userService;

    public RefreshToken createRefreshToken(Long userId) {
        User user = userService.getUserById(userId);

        // Удаляем старые токены пользователя
        refreshTokenRepository.deleteByUser(user);

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(UUID.randomUUID().toString())
                .expiryDate(LocalDateTime.now().plusDays(30))
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    public RefreshToken findByToken(String token) {
        return refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> ResourceNotFoundException.byField("RefreshToken", token));
    }

    public void deleteByUserId(Long userId) {
        User user = userService.getUserById(userId);
        refreshTokenRepository.deleteByUser(user);
    }

    public void cleanExpired() {
        refreshTokenRepository.deleteByExpiryDateBefore(LocalDateTime.now());
    }
}