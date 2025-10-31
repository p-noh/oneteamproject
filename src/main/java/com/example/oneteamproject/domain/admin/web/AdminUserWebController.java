package com.example.oneteamproject.domain.admin.web;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

@Controller
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserWebController {
    public String showUserManage(Model model) {
        model.addAttribute("headerTitle", "회원 관리");
        return "admin/users";
    }
}
