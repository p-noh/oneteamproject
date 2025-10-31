package com.example.oneteamproject.domain.admin.web;

import com.example.oneteamproject.domain.admin.dto.AdminCommentSummaryDTO;
import com.example.oneteamproject.domain.admin.service.AdminCommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/comments")
@PreAuthorize("hasRole('ADMIN')")
public class AdminCommentWebController {
/*
    private final AdminCommentService adminCommentService;

    @GetMapping
    public String manage(
            @RequestParam(defaultValue = "false") boolean onlyDeleted,
            @RequestParam(required = false) Long postId,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id,desc") String sort,
            Model model
    ) {
        Sort sortSpec;
        try {
            String[] parts = sort.split(",", 2);
            sortSpec = Sort.by("asc".equalsIgnoreCase(parts[1]) ? Sort.Direction.ASC : Sort.Direction.DESC, parts[0]);
        } catch (Exception e) {
            sortSpec = Sort.by(Sort.Direction.DESC, "id");
        }
        Pageable pageable = PageRequest.of(page, size, sortSpec);
        Page<AdminCommentSummaryDTO> result = adminCommentService.list(onlyDeleted, postId, userId, pageable);

        model.addAttribute("page", result);
        model.addAttribute("onlyDeleted", onlyDeleted);
        model.addAttribute("postId", postId);
        model.addAttribute("userId", userId);
        model.addAttribute("sort", sort);
        model.addAttribute("size", size);

        return "admin/commentManage";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        AdminCommentSummaryDTO dto = adminCommentService.getOne(id);
        model.addAttribute("comment", dto);
        return "admin/commentDetail";
    }*/
    @GetMapping
    public String commentManage(){
        return "admin/comments";
    }
}
