package com.example.oneteamproject.domain.comment.controller;

import com.example.oneteamproject.domain.comment.dto.CommentRequestDto;
import com.example.oneteamproject.domain.comment.dto.CommentResponseDto;
import com.example.oneteamproject.domain.comment.service.CommentService;
import com.example.oneteamproject.global.security.CustomUserDetails;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PageableDefault;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/comments")
@RequiredArgsConstructor
public class CommentWebController {

    private final CommentService commentService;

    // 게시글별 댓글 목록 페이지
    @GetMapping("/post/{postId}")
    public String getCommentsByPost(
            @PathVariable Long postId,
            @PageableDefault(size = 5) Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model
    ) {
        Page<CommentResponseDto> comments = commentService.getCommentsByPost(postId, pageable);
        model.addAttribute("comments", comments);
        return "comments/postComments";
    }

    // 유저별 댓글 목록 페이지 (관리자용)
    @GetMapping("/user/{userId}")
    public String getCommentsByUser(
            @PathVariable Long userId,
            Pageable pageable,
            Model model
    ) {
        model.addAttribute("comments", commentService.getCommentsByUser(userId, pageable));
        return "comments/userComments";
    }

    // 전체 댓글 목록 페이지 (관리자용)
    @GetMapping
    public String getAllComments(Pageable pageable, Model model) {
        model.addAttribute("comments", commentService.getAllComments(pageable));
        return "comments/allComments";
    }

    // 단일 댓글 조회 페이지
    @GetMapping("/{id}")
    public String getCommentById(@PathVariable Long id, Model model) {
        CommentResponseDto comment = commentService.getCommentById(id);
        model.addAttribute("comment", comment);
        return "comments/commentDetail";
    }

    // 댓글 작성 폼
    @GetMapping("/create")
    public String createCommentForm(Model model) {
        model.addAttribute("comment", new CommentRequestDto());
        return "comments/commentForm";
    }

    // 댓글 작성 처리
    @PostMapping("/create")
    public String createComment(@ModelAttribute CommentRequestDto dto) {
        //commentService.createComment(dto);
        return "redirect:/comments/post/" + dto.getPostId();
    }

    // 댓글 수정 폼
    @GetMapping("/edit/{id}")
    public String editCommentForm(@PathVariable Long id, Model model) {
        CommentResponseDto comment = commentService.getCommentById(id);
        model.addAttribute("comment", comment);
        return "comments/commentEditForm";
    }

    // 댓글 수정 처리
    @PostMapping("/edit/{id}")
    public String updateComment(@PathVariable Long id, @ModelAttribute CommentRequestDto dto) {
        commentService.updateComment(id, dto);
        return "redirect:/comments/" + id;
    }

    // ===================== 수정 포인트 =====================
    // BEFORE: userId 대신 postId를 서비스 delete 파라미터로 전달(혼동 위험)
    // @PostMapping("/delete/{id}")
    // public String deleteComment(@PathVariable Long id, @RequestParam Long postId) {
    //     commentService.deleteComment(id, postId);
    //     return "redirect:/comments/post/" + postId;
    // }

    // AFTER: 인증 사용자 정보로 userId 전달(서비스 시그니처와 일치)
    @PostMapping("/delete/{id}")
    public String deleteComment(@PathVariable Long id,
                                @RequestParam Long postId,
                                @AuthenticationPrincipal CustomUserDetails user) {
        commentService.deleteComment(id, user.getUserId());
        return "redirect:/comments/post/" + postId;
    }
    // =====================================================
}
