package com.lynkster.backend.auth.controller;

import com.lynkster.backend.auth.dto.request.*;
import com.lynkster.backend.auth.dto.response.LoginResponse;
import com.lynkster.backend.auth.dto.response.LoginResult;
import com.lynkster.backend.auth.dto.response.RefreshTokenResponse;
import com.lynkster.backend.user.dto.response.UserDto;
import com.lynkster.backend.auth.service.AuthService;
import com.lynkster.backend.auth.service.EmailVerificationService;
import com.lynkster.backend.auth.service.RefreshTokenCookieService;
import com.lynkster.backend.common.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final EmailVerificationService emailVerificationService;
    private final RefreshTokenCookieService refreshTokenCookieService;

    /**
     * Registers a new user and initiates email verification.
     * The account remains unverified until the user confirms their email
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserDto>> register(@Valid @RequestBody RegisterRequest request) {

        UserDto registeredUser = authService.register(request);

        ApiResponse<UserDto> response = ApiResponse.response(
                true,
                "User registered successfully",
                registeredUser,
                HttpStatus.CREATED.value()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    /**
     * Verifies a user's email address using a single-use token
     */
    @PostMapping("/verify-email")
    public ResponseEntity<ApiResponse<Void>> verifyEmail(@RequestParam String token) {
        emailVerificationService.verifyEmail(token);

        ApiResponse<Void> response = ApiResponse.response(
                true,
                "Email verified successfully",
                null,
                HttpStatus.OK.value()
        );

        return ResponseEntity.ok(response);
    }


    /**
     * Requests a new verification email for an unverified account
     */
    @PostMapping("/resend-verification")
    public ResponseEntity<ApiResponse<Void>> resendVerificationEmail(@Valid @RequestBody ResendVerificationRequest request) {

        emailVerificationService.resendVerificationEmail(request.email());

        ApiResponse<Void> response = ApiResponse.response(
                true,
                "If the email address is registered and not verified, a verification email will be sent.",
                null,
                HttpStatus.OK.value()
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Authenticates a user and returns a JWT access token
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request,
            HttpServletResponse servletResponse) {

        // Authenticate the user and generate tokens
        LoginResult loginResult = authService.login(request);

        // Add refresh token as an HttpOnly cookie
        refreshTokenCookieService.addRefreshTokenCookie(
                servletResponse,
                loginResult.refreshToken()
        );

        LoginResponse loginResponse = loginResult.loginResponse();

        ApiResponse<LoginResponse> response = ApiResponse.response(
                true,
                "Login successful",
                loginResponse,
                HttpStatus.OK.value()
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Refreshes an access token using the refresh token cookie.
     */
    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<RefreshTokenResponse>> refreshToken(
            HttpServletRequest request) {

        // Retrieve refresh token from cookies
        String refreshToken = refreshTokenCookieService.getRefreshTokenFromCookies(request);

        // Generate a new access token
        RefreshTokenResponse refreshTokenResponse =
                authService.refreshToken(refreshToken);

        ApiResponse<RefreshTokenResponse> response = ApiResponse.response(
                true,
                "Access token refreshed successfully",
                refreshTokenResponse,
                HttpStatus.OK.value()
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Logs out a user by revoking the refresh token and removing the cookie.
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            HttpServletRequest request,
            HttpServletResponse servletResponse
    ) {

        // Retrieve refresh token from cookies
        String refreshToken = refreshTokenCookieService.getRefreshTokenFromCookies(request);

        // Revoke the current refresh token
        authService.logout(refreshToken);

        // Remove the refresh token cookie
        refreshTokenCookieService.removeRefreshTokenCookie(servletResponse);

        ApiResponse<Void> response = ApiResponse.response(
                true,
                "Logout successful",
                null,
                HttpStatus.OK.value()
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Processes a password reset request
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {

        // Process the password reset request
        authService.forgotPassword(request.email());

        ApiResponse<Void> response = ApiResponse.response(
                true,
                "If the email address is registered, a password reset email will be sent.",
                null,
                HttpStatus.OK.value()
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Resets the user's password using a valid password reset token
     */
    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request
    ) {

        // Reset the user's password
        authService.resetPassword(request.token(), request.newPassword());

        ApiResponse<Void> response = ApiResponse.response(
                true,
                "Password reset successfully",
                null,
                HttpStatus.OK.value()
        );

        return ResponseEntity.ok(response);
    }
}


