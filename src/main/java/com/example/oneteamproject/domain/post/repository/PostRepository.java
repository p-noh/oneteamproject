package com.example.oneteamproject.domain.post.repository;

import com.example.oneteamproject.domain.post.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PostRepository extends JpaRepository<Post,Long> {
    //닉네임별 조회, 게시판별 조회,검색기능 , 정렬 (최신순 ,rating 순)  // 삭제 되지 않은걸로 매번 조회 하고싶을땐 @where 을 붙혀준다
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
}
