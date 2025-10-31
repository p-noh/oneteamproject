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

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/comments")
@PreAuthorize("hasRole('ADMIN')")
public class AdminCommentController {

    private final AdminCommentService adminCommentService;

    /*@GetMapping
    public ApiResponse<PagePayload<AdminCommentSummaryDTO>> list(
            @RequestParam(defaultValue = "false") boolean onlyDeleted,
            @RequestParam(required = false) Long postId,
            @RequestParam(required = false) Long userId,
            Pageable pageable
    ) {
        Page<AdminCommentSummaryDTO> page = adminCommentService.list(onlyDeleted, postId, userId, pageable);
        return ApiResponse.ok(PagePayload.from(page));
    }*/

    @GetMapping("/{id}")
    public ApiResponse<AdminCommentSummaryDTO> getOne(@PathVariable Long id) {
        return ApiResponse.ok(adminCommentService.getOne(id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        adminCommentService.softDelete(id);
        return ApiResponse.ok();
    }

    // (1) 게시판 + 삭제여부 + 페이징 조회 (기존 list 대체)
    @GetMapping
    public ApiResponse<PagePayload<AdminCommentSummaryDTO>> list(
            @RequestParam(defaultValue = "false") boolean onlyDeleted,
            @RequestParam(required = false) Long boardId,   // ✅ 게시판 필터 추가
            Pageable pageable
    ) {
        Page<AdminCommentSummaryDTO> page = adminCommentService.list(onlyDeleted, boardId, pageable);
        return ApiResponse.ok(PagePayload.from(page));
    }

    // (2) 검색 기능
    @GetMapping("/search")
    public ApiResponse<PagePayload<AdminCommentSummaryDTO>> search(
            @RequestParam String type,
            @RequestParam String keyword,
            @RequestParam(defaultValue = "false") boolean onlyDeleted,
            @RequestParam(required = false) Long boardId,
            Pageable pageable
    ) {
        Page<AdminCommentSummaryDTO> page = adminCommentService.search(type, keyword, onlyDeleted, boardId, pageable);
        return ApiResponse.ok(PagePayload.from(page));
    }

    // (3) 벌크 삭제
    @DeleteMapping("/bulk")
    public ApiResponse<Void> bulkDelete(@RequestBody List<Long> ids) {
        adminCommentService.softDeleteBulk(ids);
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
