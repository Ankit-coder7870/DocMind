package com.doc.dto;

import com.doc.entity.Role;


public record UserDto(
        Long id,
        String username,
        String email,
        Role role
) {
}
