package com.example.bt5.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshRequest(
        @NotBlank(message = "Refresh Token không được để trống.") String refreshToken
) {
}
