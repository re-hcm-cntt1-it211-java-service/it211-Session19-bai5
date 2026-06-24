package com.example.bt5.controller;

import com.example.bt5.dto.RevokeResponse;
import com.example.bt5.service.AuthService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AuthService authService;

    public AdminController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/revoke/{username}")
    public RevokeResponse revokeUser(@PathVariable String username) {
        return authService.revokeAllForTargetUser(username);
    }
}
