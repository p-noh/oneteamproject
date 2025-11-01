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
            @AuthenticationPrincipal CustomUserDetails userDetails, // 로그인 유저 정보
            Model model
    ) {
        String currentUserNickName = userDetails.getNickName(); // 현재 로그인한 유저 닉네임
        Page<CommentResponseDto> comments = commentService.getCommentsByPost(postId, pageable, currentUserNickName);

        model.addAttribute("comments", comments);
        return "comments/postComments"; // Thymeleaf 템플릿
    }

    // 유저별 댓글 목록 페이지 (관리자용)
    @GetMapping("/user/{userId}")
    public String getCommentsByUser(
            @PathVariable Long userId,
            Pageable pageable,
            Model model
    ) {
        model.addAttribute("comments", commentService.getCommentsByUser(userId, pageable));
        return "comments/userComments"; // templates/comments/userComments.html
    }

    // 전체 댓글 목록 페이지 (관리자용)
    @GetMapping
    public String getAllComments(Pageable pageable, Model model) {
        model.addAttribute("comments", commentService.getAllComments(pageable));
        return "comments/allComments"; // templates/comments/allComments.html
    }

    // 단일 댓글 조회 페이지
    @GetMapping("/{id}")
    public String getCommentById(@PathVariable Long id, Model model) {
        CommentResponseDto comment = commentService.getCommentById(id);
        model.addAttribute("comment", comment);
        return "comments/commentDetail"; // templates/comments/commentDetail.html
    }

    // 댓글 작성 폼
    @GetMapping("/create")
    public String createCommentForm(Model model) {
        model.addAttribute("comment", new CommentRequestDto());
        return "comments/commentForm"; // templates/comments/commentForm.html
    }

    // 댓글 작성 처리
    @PostMapping("/create")
    public String createComment(@ModelAttribute CommentRequestDto dto) {
        //commentService.createComment(dto);
        return "redirect:/comments/post/" + dto.getPostId(); // 작성 후 해당 게시글 댓글 목록으로
    }

    // 댓글 수정 폼
    @GetMapping("/edit/{id}")
    public String editCommentForm(@PathVariable Long id, Model model) {
        CommentResponseDto comment = commentService.getCommentById(id);
        model.addAttribute("comment", comment);
        return "comments/commentEditForm"; // templates/comments/commentEditForm.html
    }

    // 댓글 수정 처리
    @PostMapping("/edit/{id}")
    public String updateComment(@PathVariable Long id, @ModelAttribute CommentRequestDto dto) {
        commentService.updateComment(id, dto);
        return "redirect:/comments/" + id; // 수정 후 상세 페이지로
    }

    // 댓글 삭제
    @PostMapping("/delete/{id}")
    public String deleteComment(@PathVariable Long id, @RequestParam Long postId) {
        commentService.deleteComment(id);
        return "redirect:/comments/post/" + postId; // 삭제 후 게시글 댓글 목록으로
    }
}