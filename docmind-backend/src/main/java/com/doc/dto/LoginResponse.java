package com.doc.dto;


public record LoginResponse(
        String accessToken,
        UserDto user
) {
}
