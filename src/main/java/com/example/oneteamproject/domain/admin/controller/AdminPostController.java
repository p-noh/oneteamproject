package com.example.oneteamproject.domain.admin.controller;

import com.example.oneteamproject.domain.admin.dto.AdminPostDetailDTO;
import com.example.oneteamproject.domain.admin.dto.AdminPostSummaryDTO;
import com.example.oneteamproject.domain.admin.service.AdminPostService;
import com.example.oneteamproject.global.common.ApiResponse;
import com.example.oneteamproject.global.common.PagePayload;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/posts")
@PreAuthorize("hasRole('ADMIN')")
public class AdminPostController {

    private final AdminPostService adminPostService;

    /** 목록: ?onlyDeleted=true 지원, 페이징(PageableConfig로 1-index 적용됨) */
    @GetMapping
    public ApiResponse<PagePayload<AdminPostSummaryDTO>> list(
            @RequestParam(defaultValue = "false") boolean onlyDeleted,
            Pageable pageable
    ) {
        Page<AdminPostSummaryDTO> page = adminPostService.findPosts(onlyDeleted, pageable);
        return ApiResponse.ok(PagePayload.from(page));
    }

    /** 단건 조회: 삭제 포함 */
    @GetMapping("/{id}")
    public ApiResponse<AdminPostDetailDTO> getOne(@PathVariable Long id) {
        return ApiResponse.ok(adminPostService.findOne(id));
    }

    /** 소프트 삭제(멱등) */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        adminPostService.softDelete(id);
        return ApiResponse.ok();
    }
/*
    *//** 복구(멱등) *//*
    @PostMapping("/{id}/restore")
    public ApiResponse<Void> restore(@PathVariable Long id) {
        adminPostService.restore(id);
        return ApiResponse.ok();
    }
    */
}