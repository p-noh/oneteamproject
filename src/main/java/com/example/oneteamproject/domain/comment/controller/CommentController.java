package com.example.oneteamproject.domain.comment.controller;

import com.example.oneteamproject.domain.comment.dto.CommentRequestDto;
import com.example.oneteamproject.domain.comment.dto.CommentResponseDto;
import com.example.oneteamproject.domain.comment.service.CommentService;
import com.example.oneteamproject.global.common.ApiResponse;
import com.example.oneteamproject.global.common.PagePayload;
import com.example.oneteamproject.global.security.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/comments")
public class CommentController {

    private final CommentService commentService;

    /** 게시글별 댓글 목록 (페이지) */
    @GetMapping("/post/{postId}")
    public ResponseEntity<ApiResponse<PagePayload<CommentResponseDto>>> getCommentsByPost(
            @PathVariable Long postId,
            Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        Page<CommentResponseDto> page = commentService.getCommentsByPost(postId, pageable);
        return ResponseEntity.ok(ApiResponse.ok(PagePayload.from(page)));
    }

    /** 유저별 댓글 목록 (페이지) */
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<PagePayload<CommentResponseDto>>> getCommentsByUser(
            @PathVariable Long userId,
            Pageable pageable
    ) {
        Page<CommentResponseDto> page = commentService.getCommentsByUser(userId, pageable);
        return ResponseEntity.ok(ApiResponse.ok(PagePayload.from(page)));
    }

    /** 전체 댓글 목록 (페이지) */
    @GetMapping
    public ResponseEntity<ApiResponse<PagePayload<CommentResponseDto>>> getAllComments(Pageable pageable) {
        Page<CommentResponseDto> page = commentService.getAllComments(pageable);
        return ResponseEntity.ok(ApiResponse.ok(PagePayload.from(page)));
    }

    /** 단건 조회 */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CommentResponseDto>> getCommentById(@PathVariable Long id) {
        CommentResponseDto dto = commentService.getCommentById(id);
        return ResponseEntity.ok(ApiResponse.ok(dto));
    }

    /** 생성 */
    @PostMapping
    public ResponseEntity<ApiResponse<CommentResponseDto>> createComment(@Valid @RequestBody CommentRequestDto dto, @AuthenticationPrincipal CustomUserDetails customUserDetails) {
        CommentResponseDto created = commentService.createComment(dto, customUserDetails.getUser());
        return ResponseEntity.ok(ApiResponse.ok(created));
        // created 위치 헤더까지 원하면 .created(URI.create("/api/comments/" + created.getId())) 로 변경
    }

    /** 수정 */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CommentResponseDto>> updateComment(
            @PathVariable Long id,
            @Valid @RequestBody CommentRequestDto dto
    ) {
        CommentResponseDto updated = commentService.updateComment(id, dto);
        return ResponseEntity.ok(ApiResponse.ok(updated));
    }

    /** 삭제(soft든 hard든 네 서비스 규칙 따름) */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteComment(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails customUserDetails // 로그인 사용자 정보
    ) {
        Long userId = customUserDetails.getUserId();
        //Long userId = userDetails != null ? userDetails.getUser().getId() : null;
        //log.debug("삭제 요청 받은 댓글 ID: {}, 요청 사용자 ID: {}, 댓글 작성자 본인/관리자: {}", id, userId, );
        log.debug("삭제 요청 받은 댓글 ID: {}, 요청 사용자 ID: {}", id, userId);

        commentService.deleteComment(id, userId); // 실제 삭제 로직
        return ResponseEntity.ok(ApiResponse.ok());
    }
}
