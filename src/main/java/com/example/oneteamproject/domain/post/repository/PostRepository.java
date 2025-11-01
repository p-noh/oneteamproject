package com.example.oneteamproject.domain.post.repository;

import com.example.oneteamproject.domain.post.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PostRepository extends JpaRepository<Post,Long>, PostRepositoryCustom {
                                                                        //QueryDSL ,jpa문법으로 쿼리 짜는법


    // 최신순 조회
    @Query("SELECT p FROM Post p WHERE p.deletedAt IS NULL ORDER BY p.createdAt DESC")
    Page<Post> findAllByOrderByCreatedAtDesc(Pageable pageable);

    // 별점순 조회 (예: rating 기준)
    @Query("SELECT p FROM Post p WHERE p.deletedAt IS NULL ORDER BY p.rating DESC")//jpql
    Page<Post> findAllByOrderByRatingDesc(Pageable pageable);

    // 검색기능 : 특정 게시판의 게시글 조회 , 특정 닉네임별 조회
    @Query("SELECT p FROM Post p WHERE p.board.id = :boardId AND p.deletedAt IS NULL")
    Page<Post> findByBoardId(@Param("boardId")Long boardId, Pageable pageable); //BoardName 으로 해야하나 ?

    @Query("SELECT p FROM Post p WHERE p.user.nickName = :nickName AND p.deletedAt IS NULL")
    Page<Post> findByUser_NickName(@Param("nickName")String nickName, Pageable pageable); // userId 로 해도 되지않을까 ? 특정회원의 작성 게시글 조회 느낌으로
    //Id 밑에 밑줄은 user 엔티티안에 userId Id로 바꾸면 정상작동될듯?

    // 유저용 게시글 조회
    Page<Post> findByUser_IdAndDeletedAtIsNull(Long userId, Pageable pageable);

    Page<Post> findByUser_IdAndTitleContainingAndDeletedAtIsNull(Long userId, String keyword, Pageable pageable);

    Page<Post> findByUser_IdAndBoard_BoardNameContainingAndDeletedAtIsNull(Long userId, String boardName, Pageable pageable);

    Page<Post> findByUser_IdAndRatingAndDeletedAtIsNull(Long userId, Integer rating, Pageable pageable);

    /**
     * 관리자용: 삭제 포함 전체 조회
     */
    @Query("SELECT p FROM Post p")
    List<Post> findAllIncludingDeleted();

    /**
     * 관리자용: 삭제된 글만 조회
     */
    @Query("SELECT p FROM Post p WHERE p.deletedAt IS NOT NULL")
    List<Post> findDeletedPosts();

    //Page<PostMainDto> searchPosts(PostSearchCondition condition, Pageable pageable);
	// 활성 게시글 목록
    Page<Post> findByDeletedAtIsNull(Pageable pageable);
    Optional<Post> findByIdAndDeletedAtIsNull(Long id);

    // 삭제된 게시글 목록
    Page<Post> findByDeletedAtIsNotNull(Pageable pageable);

    // 게시글 제목 검색(전체)
    Page<Post> findByTitleContainingIgnoreCase(String keyword, Pageable pageable);
    // 활성에서 검색
    Page<Post> findByTitleContainingIgnoreCaseAndDeletedAtIsNull(String keyword, Pageable pageable);
    // 삭제에서 검색
    Page<Post> findByTitleContainingIgnoreCaseAndDeletedAtIsNotNull(String keyword, Pageable pageable);

    Page<Post> findByBoard_Id(Long boardId, Pageable pageable);
    Page<Post> findByBoard_IdAndDeletedAtIsNull(Long boardId, Pageable pageable);
    Page<Post> findByBoard_IdAndDeletedAtIsNotNull(Long boardId, Pageable pageable);

    Page<Post> findByUser_NickNameContainingIgnoreCase(String keyword, Pageable pageable);
    Page<Post> findByUser_NickNameContainingIgnoreCaseAndDeletedAtIsNull(String keyword, Pageable pageable);
    Page<Post> findByUser_NickNameContainingIgnoreCaseAndDeletedAtIsNotNull(String keyword, Pageable pageable);

    Page<Post> findByUser_Id(Long userId, Pageable pageable);
}
