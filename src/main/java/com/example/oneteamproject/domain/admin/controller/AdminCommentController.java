// src/main/java/com/example/oneteamproject/domain/admin/controller/AdminCommentController.java
package com.example.oneteamproject.domain.admin.controller;

import com.example.oneteamproject.domain.admin.dto.AdminCommentSummaryDTO;
import com.example.oneteamproject.domain.admin.service.AdminCommentService;
import com.example.oneteamproject.global.common.ApiResponse;
import com.example.oneteamproject.global.common.PagePayload;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/comments")
@PreAuthorize("hasRole('ADMIN')")
public class AdminCommentController {

    private final AdminCommentService adminCommentService;

    @GetMapping
    public ApiResponse<PagePayload<AdminCommentSummaryDTO>> list(
            @RequestParam(defaultValue = "false") boolean onlyDeleted,
            @RequestParam(required = false) Long postId,
            @RequestParam(required = false) Long userId,
            Pageable pageable
    ) {
        Page<AdminCommentSummaryDTO> page = adminCommentService.list(onlyDeleted, postId, userId, pageable);
        return ApiResponse.ok(PagePayload.from(page));
    }

    @GetMapping("/{id}")
    public ApiResponse<AdminCommentSummaryDTO> getOne(@PathVariable Long id) {
        return ApiResponse.ok(adminCommentService.getOne(id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        adminCommentService.softDelete(id);
        return ApiResponse.ok();
    }

    /*
    @PostMapping("/{id}/restore")
    public ApiResponse<Void> restore(@PathVariable Long id) {
        adminCommentService.restore(id);
        return ApiResponse.ok();
    }
    */
}
