package com.example.oneteamproject.domain.comment.controller;

import com.example.oneteamproject.domain.comment.dto.CommentRequestDto;
import com.example.oneteamproject.domain.comment.dto.CommentResponseDto;
import com.example.oneteamproject.domain.comment.service.CommentService;
import com.example.oneteamproject.global.security.CustomUserDetails;
import org.springframework.data.web.PageableDefault;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/comments")
public class CommentController {
    private CommentService commentService;


    @GetMapping("/post/{postId}")
    public Page<CommentResponseDto> getCommentsByPost(
            @PathVariable Long postId,
            Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        String currentUserNickName = userDetails.getNickName(); // getter 정확히
        return commentService.getCommentsByPost(postId, pageable, currentUserNickName);
    }

    @GetMapping("/user/{userId}")
    public Page<CommentResponseDto> getCommentsByUser(@PathVariable Long userId, Pageable pageable) {
        return commentService.getCommentsByUser(userId, pageable);
    }

    @GetMapping
    public Page<CommentResponseDto> getAllComments(Pageable pageable) {
        return commentService.getAllComments(pageable);
    }

    @GetMapping("/{id}")
    public CommentResponseDto getCommentById(@PathVariable Long id) {
        return commentService.getCommentById(id);
    }
    @PostMapping          //@Valid 설정
    public CommentResponseDto createComment(@RequestBody CommentRequestDto dto) {
        return commentService.createComment(dto);
    }

    // 댓글 수정
    @PutMapping("/{id}")
    public CommentResponseDto updateComment(@PathVariable Long id, @RequestBody CommentRequestDto dto) {
        return commentService.updateComment(id, dto);
    }

    // 댓글 삭제
    @DeleteMapping("/{id}")
    public void deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id);
    }
}

