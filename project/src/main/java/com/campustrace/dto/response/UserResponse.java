package com.campustrace.dto.response;

import com.campustrace.enums.UserRole;

public record UserResponse(Long id, String name, String email, UserRole role, Integer karmaPoints) {
}
