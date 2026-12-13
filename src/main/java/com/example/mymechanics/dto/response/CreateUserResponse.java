package com.example.mymechanics.dto.response;

public record CreateUserResponse(
        String id,
        String username,
        String email,
        String message
) {
}
