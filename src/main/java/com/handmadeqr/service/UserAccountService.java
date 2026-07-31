package com.handmadeqr.service;

import com.handmadeqr.dto.UserPasswordUpdateRequest;
import com.handmadeqr.dto.UserProfileResponse;
import com.handmadeqr.dto.UserProfileUpdateRequest;
import com.handmadeqr.entity.User;
import com.handmadeqr.entity.UserStatus;
import com.handmadeqr.repository.RefreshTokenRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserAccountService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;

    public UserAccountService(RefreshTokenRepository refreshTokenRepository, PasswordEncoder passwordEncoder) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(User user) {
        return UserProfileResponse.from(user);
    }

    @Transactional
    public UserProfileResponse updateProfile(User user, UserProfileUpdateRequest request) {
        user.updateNickname(request.nickname());
        return UserProfileResponse.from(user);
    }

    @Transactional
    public void updatePassword(User user, UserPasswordUpdateRequest request) {
        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Current password is incorrect.");
        }

        if (passwordEncoder.matches(request.newPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "New password must be different from current password.");
        }

        user.updatePassword(passwordEncoder.encode(request.newPassword()));
        refreshTokenRepository.deleteByUser(user);
    }

    @Transactional
    public void deleteAccount(User user) {
        user.updateStatus(UserStatus.DELETED);
        refreshTokenRepository.deleteByUser(user);
    }
}
