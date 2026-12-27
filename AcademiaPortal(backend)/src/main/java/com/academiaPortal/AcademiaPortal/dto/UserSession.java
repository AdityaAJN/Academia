package com.academiaPortal.AcademiaPortal.dto;

import com.academiaPortal.AcademiaPortal.entity.User;
import com.academiaPortal.AcademiaPortal.enums.Role;

// Return only public account information; never return the User entity.
public record UserSession(Long userId, String name, String email, Role role) {
    public static UserSession from(User user) {
        return new UserSession(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
}
