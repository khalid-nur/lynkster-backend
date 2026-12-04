package com.lynkster.backend.user.dto.response;

import java.util.UUID;

public record UserDto(
        UUID id,
        String username,
        String email,
        boolean emailVerified,
        String role
) {
}

