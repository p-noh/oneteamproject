package com.example.oneteamproject.domain.comment.repository;


import com.example.oneteamproject.domain.comment.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    //유저아이디별 댓글조회 여기도 user엔티티 id로 변환필요
    List<Comment> findByUserUserId/*AndDeletedAtIsNull*/(Long userId);

    //게시글별 댓글조회
    List<Comment> findByPostId/*AndDeletedAtIsNull*/(Long postId);

    //관리자용 전체?
    //Page<Comment> findBy/*DeletedAtIsNull*/(Pageable pageable);
}
