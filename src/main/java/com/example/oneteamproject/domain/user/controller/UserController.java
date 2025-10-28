package com.example.oneteamproject.domain.user.controller;

import com.example.oneteamproject.domain.user.dto.UserProfileResponse;
import com.example.oneteamproject.domain.user.service.UserService;
import com.example.oneteamproject.global.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
// [수정] import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Controller;
// [수정] import org.springframework.ui.Model;
import org.springframework.ui.Model;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public String getMyProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model
    ) {
        UserProfileResponse profile = userService.getMyProfile(userDetails);

        model.addAttribute("userProfile", profile);

        return "user/my-profile";
    }
}

