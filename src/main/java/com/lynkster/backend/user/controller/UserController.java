package com.lynkster.backend.user.controller;


import com.lynkster.backend.common.response.ApiResponse;
import com.lynkster.backend.security.AuthUserDetails;
import com.lynkster.backend.user.dto.request.UpdateProfileRequest;
import com.lynkster.backend.user.dto.response.UserDto;
import com.lynkster.backend.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * Retrieves the authenticated user's profile
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDto>> getProfile(@AuthenticationPrincipal AuthUserDetails userDetails) {

        // Retrieve the authenticated user's profile
        UserDto user = userService.getProfile(userDetails.getId());

        ApiResponse<UserDto> response = ApiResponse.response(
                true,
                "User profile retrieved successfully",
                user,
                HttpStatus.OK.value()
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Updates the authenticated user's profile
     */
    @PatchMapping("/me")
    public ResponseEntity<ApiResponse<UserDto>> updateProfile(@AuthenticationPrincipal AuthUserDetails userDetails,
            @Valid @RequestBody UpdateProfileRequest request) {

        // Update the authenticated user's profile
        UserDto user = userService.updateProfile(userDetails.getId(), request);

        ApiResponse<UserDto> response = ApiResponse.response(
                true,
                "User profile updated successfully",
                user,
                HttpStatus.OK.value()
        );

        return ResponseEntity.ok(response);
    }
}
