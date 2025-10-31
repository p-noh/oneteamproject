package com.example.oneteamproject.domain.admin.controller;

import com.example.oneteamproject.domain.admin.dto.AdminPostDetailDTO;
import com.example.oneteamproject.domain.admin.dto.AdminPostSummaryDTO;
import com.example.oneteamproject.domain.admin.service.AdminPostService;
import com.example.oneteamproject.domain.board.dto.BoardResponseDTO;
import com.example.oneteamproject.global.common.ApiResponse;
import com.example.oneteamproject.global.common.PagePayload;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/posts")
@PreAuthorize("hasRole('ADMIN')")
public class AdminPostController {

    private final AdminPostService adminPostService;

    /** 목록 */
    @GetMapping
    public ResponseEntity<ApiResponse<PagePayload<AdminPostSummaryDTO>>> list(
            @RequestParam(required = false) Boolean onlyDeleted,
            @RequestParam(required = false) Long boardId,  // 추가
            Pageable pageable
    ) {
        Page<AdminPostSummaryDTO> page;

        if (onlyDeleted == null && boardId == null) {
            page = adminPostService.getPosts(pageable);
        } else {
            page = adminPostService.findPosts(onlyDeleted, boardId, pageable);
        }

        return ResponseEntity.ok(ApiResponse.ok(PagePayload.from(page)));
    }

    /** 단건 조회: 삭제된 글 포함 */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AdminPostDetailDTO>> getOne(@PathVariable Long id) {
        AdminPostDetailDTO dto = adminPostService.findPostById(id);
        return ResponseEntity.ok(ApiResponse.ok(dto));
    }

    // 삭제
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteOne(@PathVariable Long id) {
        adminPostService.deletePost(id);
        return ResponseEntity.ok(ApiResponse.ok());
    }

    // TODO : 벌크 삭제
    @DeleteMapping("/bulk")
    public ResponseEntity<ApiResponse<Void>> deleteMultiple(@RequestBody List<Long> ids) {
        adminPostService.deletePosts(ids);
        return ResponseEntity.ok(ApiResponse.ok());
    }



    // 검색 추가
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PagePayload<AdminPostSummaryDTO>>> searchPosts(
            @RequestParam String keyword,
            @RequestParam String type, // title or author
            @RequestParam(required = false) Boolean onlyDeleted,
            @RequestParam(required = false) Long boardId,
            Pageable pageable
    ) {
        Page<AdminPostSummaryDTO> page = adminPostService.searchPosts(keyword, type, onlyDeleted, boardId, pageable);
        return ResponseEntity.ok(ApiResponse.ok(PagePayload.from(page)));
    }


}