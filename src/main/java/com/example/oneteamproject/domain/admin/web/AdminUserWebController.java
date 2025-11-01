package com.example.oneteamproject.domain.admin.web;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/admin/users")
public class AdminUserWebController {

    // 회원 목록 페이지
    @GetMapping
    public String showUserManagePage(Model model) {
        model.addAttribute("headerTitle", "회원 관리");
        return "admin/users";
    }

    // 회원 상세 페이지
    @GetMapping("/{id}")
    public String showUserDetailPage(@PathVariable Long id, Model model) {
        model.addAttribute("userId", id);
        model.addAttribute("headerTitle", "회원 관리");
        return "admin/user-detail"; // templates/admin/user-detail.html
    }
}
