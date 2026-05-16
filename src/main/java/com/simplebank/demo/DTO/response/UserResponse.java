package com.simplebank.demo.DTO.response;

import java.time.LocalDateTime;

import com.simplebank.demo.Entity.Role;
import com.simplebank.demo.Entity.User;

public record UserResponse(
        Long id,
        String email,
        Role role,
        LocalDateTime createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}
