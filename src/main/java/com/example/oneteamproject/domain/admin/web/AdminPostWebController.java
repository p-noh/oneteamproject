package com.example.oneteamproject.domain.admin.web;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 관리자 - 게시글 관리 페이지 (HTML 렌더링용)
 * 실제 데이터는 AdminPostController (REST API)에서 처리
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/posts")
@PreAuthorize("hasRole('ADMIN')")
public class AdminPostWebController {

    @GetMapping
    public String showPostManagementPage(Model model) {
        model.addAttribute("headerTitle", "게시글 관리");
        return "admin/posts"; // templates/admin/posts.html
    }
}
