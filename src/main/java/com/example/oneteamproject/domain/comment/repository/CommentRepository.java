package com.example.oneteamproject.domain.comment.repository;

import com.example.oneteamproject.domain.comment.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * 규약:
 * - 일반/사용자 화면: 활성(삭제 안 됨)만 사용 -> DeletedAtIsNull
 * - 관리자 화면: 활성/삭제 탭 분리 -> DeletedAtIsNull / DeletedAtIsNotNull
 * - 합본 조회는 제공하지 않음
 */
public interface CommentRepository extends JpaRepository<Comment, Long> {

    //유저아이디별 댓글조회 여기도 user엔티티 id로 변환필요
    Page<Comment> findByUser_Id(Long userId, Pageable pageable);

    //게시글별 댓글조회
    Page<Comment> findByPost_Id(Long postId, Pageable pageable);

    //관리자용 댓글 페이징
    Page<Comment> findAll(Pageable pageable);

    Page<Comment> findByPostIdOrderByCreatedAtDesc(Long postId,Pageable pageable);

    // ===================== 수정 포인트 =====================
    // BEFORE: 최신순이 아니라 postId 기준 정렬 -> 페이지 증가/최신노출에 문제
    // Page<Comment> findByPostIdAndDeletedAtIsNullOrderByPostId(Long postId,Pageable pageable);

    // AFTER: 삭제되지 않은 것만 + 생성일 내림차순(최신이 1페이지 상단)
    Page<Comment> findByPostIdAndDeletedAtIsNullOrderByCreatedAtDesc(Long postId, Pageable pageable);
    // =====================================================

    // 활성(삭제 안 됨)
    Page<Comment> findByDeletedAtIsNull(Pageable pageable);
    Page<Comment> findByUser_IdAndDeletedAtIsNull(Long userId, Pageable pageable);
    Page<Comment> findByPost_IdAndDeletedAtIsNull(Long postId, Pageable pageable);
    Page<Comment> findByPost_IdAndUser_IdAndDeletedAtIsNull(Long postId, Long userId, Pageable pageable);

    // 삭제만
    Page<Comment> findByDeletedAtIsNotNull(Pageable pageable);
    Page<Comment> findByUser_IdAndDeletedAtIsNotNull(Long userId, Pageable pageable);
    Page<Comment> findByPost_IdAndDeletedAtIsNotNull(Long postId, Pageable pageable);
    Page<Comment> findByPost_IdAndUser_IdAndDeletedAtIsNotNull(Long postId, Long userId, Pageable pageable);

    // 벌크 소프트 삭제(JPQL)
    @Modifying
    @Query("update Comment c set c.deletedAt = CURRENT_TIMESTAMP where c.id in :ids and c.deletedAt is null")
    int softDeleteByIds(List<Long> ids);

    /* // 벌크 복원
    @Modifying
    @Query("update Comment c set c.deletedAt = null where c.id in :ids and c.deletedAt is not null")
    int restoreByIds(List<Long> ids);
    */

    // 유저 테이블
    // [추가] "내 작성댓글" 검색용 2개
    Page<Comment> findByUser_IdAndCommentContentContainingAndDeletedAtIsNull(Long userId, String content, Pageable pageable);
    Page<Comment> findByUser_IdAndPost_TitleContainingAndDeletedAtIsNull(Long userId, String postTitle, Pageable pageable);

    // 게시판별 댓글
    Page<Comment> findByPost_Board_IdAndDeletedAtIsNull(Long boardId, Pageable pageable);
    Page<Comment> findByPost_Board_IdAndDeletedAtIsNotNull(Long boardId, Pageable pageable);

    // 검색용
    @Query("""
    SELECT c FROM Comment c
    WHERE (:boardId IS NULL OR c.post.board.id = :boardId)
      AND (:onlyDeleted = false AND c.deletedAt IS NULL OR :onlyDeleted = true AND c.deletedAt IS NOT NULL)
      AND LOWER(c.post.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
""")
    Page<Comment> searchByPostTitle(@Param("keyword") String keyword,
                                    @Param("boardId") Long boardId,
                                    @Param("onlyDeleted") boolean onlyDeleted,
                                    Pageable pageable);

    @Query("SELECT c FROM Comment c WHERE c.commentContent LIKE concat('%', :keyword, '%')")
    Page<Comment> searchByContent(@Param("keyword") String keyword,
                                  @Param("boardId") Long boardId,
                                  @Param("onlyDeleted") boolean onlyDeleted,
                                  Pageable pageable);

    @Query("""
    SELECT c FROM Comment c
    WHERE (:boardId IS NULL OR c.post.board.id = :boardId)
      AND (:onlyDeleted = false AND c.deletedAt IS NULL OR :onlyDeleted = true AND c.deletedAt IS NOT NULL)
      AND LOWER(c.user.nickName) LIKE LOWER(CONCAT('%', :keyword, '%'))
""")
    Page<Comment> searchByUserNickName(@Param("keyword") String keyword,
                                       @Param("boardId") Long boardId,
                                       @Param("onlyDeleted") boolean onlyDeleted,
                                       Pageable pageable);

    Page<Comment> findByPost_Board_Id(Long boardId, Pageable pageable);
}
