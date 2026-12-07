package com.doc.dto;

public record RegisterUserRequest(
        String username,
        String email,
        String password
) {
}
