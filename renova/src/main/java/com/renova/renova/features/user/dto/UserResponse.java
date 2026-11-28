package com.renova.renova.features.user.dto;

import com.renova.renova.features.user.User;
import com.renova.renova.features.user.UserRole;

public record UserResponse(
        String userId,
        String name,
        String email,
        String phone,
        UserRole userRole
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getUserRole()
        );
    }
}