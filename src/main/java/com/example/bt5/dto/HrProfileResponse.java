package com.example.bt5.dto;

import java.util.List;

public record HrProfileResponse(
        String username,
        List<String> roles,
        String message
) {
}
