package com.example.oneteamproject.domain.comment.repository;


import com.example.oneteamproject.domain.comment.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    //유저아이디별 댓글조회 여기도 user엔티티 id로 변환필요
    Page<Comment> findByUser_Id(Long userId, Pageable pageable);

    //게시글별 댓글조회
    Page<Comment> findByPost_Id(Long postId, Pageable pageable);

    //관리자용 댓글 페이징
    Page<Comment> findAll(Pageable pageable);

    /**
     * 관리자용: 삭제 포함 전체 조회
     */
    @Query("SELECT c FROM Comment c")
    List<Comment> findAllIncludingDeleted();

    /**
     * 관리자용: 삭제된 댓글만 조회
     */
    @Query("SELECT c FROM Comment c WHERE c.deletedAt IS NOT NULL")
    List<Comment> findDeletedComments();
}
