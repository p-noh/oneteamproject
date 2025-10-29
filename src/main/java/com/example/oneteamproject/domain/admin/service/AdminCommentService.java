// src/main/java/com/example/oneteamproject/domain/admin/service/AdminCommentService.java
package com.example.oneteamproject.domain.admin.service;

import com.example.oneteamproject.domain.admin.dto.AdminCommentSummaryDTO;
import com.example.oneteamproject.domain.comment.entity.Comment;
import com.example.oneteamproject.domain.comment.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminCommentService {

    private final CommentRepository commentRepository;

    // 목록: onlyDeleted=true면 삭제 목록, 아니면 활성 목록
    public Page<AdminCommentSummaryDTO> list(boolean onlyDeleted, Long postId, Long userId, Pageable pageable) {
        Page<Comment> page;
        if (onlyDeleted) {
            if (postId != null && userId != null) {
                page = commentRepository.findByPost_IdAndUser_IdAndDeletedAtIsNotNull(postId, userId, pageable);
            } else if (postId != null) {
                page = commentRepository.findByPost_IdAndDeletedAtIsNotNull(postId, pageable);
            } else if (userId != null) {
                page = commentRepository.findByUser_IdAndDeletedAtIsNotNull(userId, pageable);
            } else {
                page = commentRepository.findByDeletedAtIsNotNull(pageable);
            }
        } else {
            if (postId != null && userId != null) {
                page = commentRepository.findByPost_IdAndUser_IdAndDeletedAtIsNull(postId, userId, pageable);
            } else if (postId != null) {
                page = commentRepository.findByPost_IdAndDeletedAtIsNull(postId, pageable);
            } else if (userId != null) {
                page = commentRepository.findByUser_IdAndDeletedAtIsNull(userId, pageable);
            } else {
                page = commentRepository.findByDeletedAtIsNull(pageable);
            }
        }
        return page.map(this::toSummary);
    }

    public AdminCommentSummaryDTO getOne(Long id) {
        Comment c = commentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("댓글을 찾을 수 없습니다."));
        return toSummary(c);
    }

    @Transactional
    public void softDelete(Long id) {
        Comment c = commentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("댓글을 찾을 수 없습니다."));
        if (c.getDeletedAt() == null) {
            c.delete(); // BaseTimeEntity.delete()
        }
    }

    /*
    @Transactional
    public void restore(Long id) {
        Comment c = commentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("댓글을 찾을 수 없습니다."));
        if (c.getDeletedAt() != null) {
            c.restore(); // BaseTimeEntity.restore() 있다고 가정 (Board에서 쓰던 그거)
        }
    }
    */

    private AdminCommentSummaryDTO toSummary(Comment c) {
        return AdminCommentSummaryDTO.builder()
                .id(c.getId())
                .postId(c.getPost().getId())
                .userId(c.getUser().getId())
                .nickName(c.getUser().getNickName())
                .commentContent(c.getCommentContent())
                .createdAt(c.getCreatedAt())
                .deletedAt(c.getDeletedAt())
                .build();
    }
}
