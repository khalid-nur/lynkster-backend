package com.lynkster.backend.user.service.impl;

import com.lynkster.backend.common.exception.UserNotFoundException;
import com.lynkster.backend.user.dto.request.UpdateProfileRequest;
import com.lynkster.backend.user.dto.response.UserDto;
import com.lynkster.backend.user.entity.User;
import com.lynkster.backend.user.mapper.UserMapper;
import com.lynkster.backend.user.repository.UserRepository;
import com.lynkster.backend.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    /**
     * Retrieves the authenticated user's profile
     */
    @Override
    @Transactional(readOnly = true)
    public UserDto getProfile(UUID userId) {

        // Retrieve the authenticated user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        return userMapper.mapUserToUserDto(user);
    }

    /**
     * Updates the authenticated user's profile
     */
    @Override
    @Transactional
    public UserDto updateProfile(UUID userId, UpdateProfileRequest request) {

        // Retrieve the authenticated user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        // Update the user's display name
        user.setUsername(request.username());

        return userMapper.mapUserToUserDto(user);
    }
}