package com.lynkster.backend.user.mapper;

import com.lynkster.backend.user.dto.response.UserDto;
import com.lynkster.backend.user.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    /**
     * Converts a user entity into a user response DTO
     */
    public UserDto mapUserToUserDto(User user) {
        return new UserDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.isEmailVerified(),
                user.getRole().getName().name()
        );
    }
}
