package com.example.bt5.controller;

import com.example.bt5.dto.HrProfileResponse;
import com.example.bt5.model.UserAccount;
import com.example.bt5.service.UserAccountService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/hr")
public class HrController {
    private final UserAccountService userAccountService;

    public HrController(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    @GetMapping("/profile")
    public HrProfileResponse profile(Authentication authentication) {
        UserAccount user = userAccountService.getByUsername(authentication.getName());
        return new HrProfileResponse(user.getUsername(), user.getRoles(), "Truy cập dữ liệu nhân sự thành công.");
    }
}
