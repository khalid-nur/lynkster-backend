package com.lynkster.backend.auth.dto.response;

import com.lynkster.backend.user.dto.response.UserDto;

public record LoginResponse(
        String accessToken,
        String tokenType,
        UserDto user
) {
}

