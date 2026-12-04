package com.lynkster.backend.user.service;

import com.lynkster.backend.user.dto.request.UpdateProfileRequest;
import com.lynkster.backend.user.dto.response.UserDto;

import java.util.UUID;

public interface UserService {

    /**
     * Retrieves the authenticated user's profile
     */
    UserDto getProfile(UUID userId);

    /**
     * Updates the authenticated user's profile
     */
    UserDto updateProfile(UUID userId, UpdateProfileRequest request);
}
