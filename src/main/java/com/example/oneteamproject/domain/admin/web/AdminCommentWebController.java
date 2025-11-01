package com.example.oneteamproject.domain.admin.web;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/comments")
@PreAuthorize("hasRole('ADMIN')")
public class AdminCommentWebController {
    @GetMapping
    public String commentManage(Model model) {
        model.addAttribute("headerTitle", "댓글 관리");
        return "admin/comments";
    }
}
