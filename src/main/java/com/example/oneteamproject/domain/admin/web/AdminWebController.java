package com.example.oneteamproject.domain.admin.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.access.prepost.PreAuthorize;

@Controller
@PreAuthorize("hasRole('ADMIN')")

public class AdminWebController {

    @GetMapping("/admin")
    public String adminHome() {
        return "admin/adminMain";
    }
}
