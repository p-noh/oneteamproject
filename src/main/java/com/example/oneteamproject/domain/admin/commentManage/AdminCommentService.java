// src/main/java/com/example/oneteamproject/domain/admin/service/AdminCommentService.java
package com.example.oneteamproject.domain.admin.commentManage;

import com.example.oneteamproject.domain.comment.entity.Comment;
import com.example.oneteamproject.domain.comment.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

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

    // 게시판 + 삭제여부 기반 목록 조회
    public Page<AdminCommentSummaryDTO> list(Boolean onlyDeleted, Long boardId, Pageable pageable) {
        Page<Comment> page;
        if(onlyDeleted == null){
            page = (boardId != null)
                    ? commentRepository.findByPost_Board_Id(boardId, pageable)
                    : commentRepository.findAll(pageable);
        } else if (onlyDeleted) {
            page = (boardId != null)
                    ? commentRepository.findByPost_Board_IdAndDeletedAtIsNotNull(boardId, pageable)
                    : commentRepository.findByDeletedAtIsNotNull(pageable);
        } else {
            page = (boardId != null)
                    ? commentRepository.findByPost_Board_IdAndDeletedAtIsNull(boardId, pageable)
                    : commentRepository.findByDeletedAtIsNull(pageable);
        }
        return page.map(this::toSummary);
    }

    // 검색 기능
    public Page<AdminCommentSummaryDTO> search(String type, String keyword, boolean onlyDeleted, Long boardId, Pageable pageable) {
        Page<Comment> page;
        switch (type) {
            case "title" -> page = commentRepository.searchByPostTitle(keyword, boardId, onlyDeleted, pageable);
            case "content" -> page = commentRepository.searchByContent(keyword, boardId, onlyDeleted, pageable);
            case "author" -> page = commentRepository.searchByUserNickName(keyword, boardId, onlyDeleted, pageable);
            default -> throw new IllegalArgumentException("잘못된 검색 타입입니다.");
        }
        return page.map(this::toSummary);
    }

    // 벌크 삭제
    @Transactional
    public void softDeleteBulk(List<Long> ids) {
        commentRepository.softDeleteByIds(ids);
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
                .postTitle(c.getPost().getTitle())
                .boardName(c.getPost().getBoard().getBoardName())
                .userId(c.getUser().getId())
                .nickName(c.getUser().getNickName())
                .commentContent(c.getCommentContent())
                .createdAt(safeDate(c.getCreatedAt()))
                .deletedAt(safeDate(c.getDeletedAt()))
                .build();
    }

    private LocalDate safeDate(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.toLocalDate() : null;
    }

}
