package com.lynkster.backend.auth.service;


import com.lynkster.backend.auth.dto.request.LoginRequest;
import com.lynkster.backend.auth.dto.request.RegisterRequest;
import com.lynkster.backend.auth.dto.response.LoginResult;
import com.lynkster.backend.auth.dto.response.RefreshTokenResponse;
import com.lynkster.backend.user.dto.response.UserDto;

public interface AuthService {

    /**
     * Registers a new user and sends an email verification request
     */
    UserDto register(RegisterRequest request);

    /**
     * Authenticates a user and returns a JWT access token
     */
    LoginResult login(LoginRequest request);

    // Refreshes the access token
    RefreshTokenResponse refreshToken(String refreshToken);

    // Logs out the user by invalidating the refresh token
    void logout(String refreshToken);

    /**
     * Processes a password reset request for the provided email
     */
    void forgotPassword(String email);

    /**
     * Resets the user's password using a valid password reset token
     */
    void resetPassword(String token, String newPassword);
}

