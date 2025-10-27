package com.example.oneteamproject.domain.post.repository;

import com.example.oneteamproject.domain.post.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PostRepository extends JpaRepository<Post,Long> {
    //닉네임별 조회, 게시판별 조회,검색기능 , 정렬 (최신순 ,rating 순)  // 삭제 되지 않은걸로 매번 조회 하고싶을땐 @where 을 붙혀준다
                                                                        //QueryDSL ,jpa문법으로 쿼리 짜는법

    // 검색기능 : 특정 게시판의 게시글 조회 , 특정 닉네임별 조회
    //List<Post> findByBoardIdAndDeletedAtIsNull(Long boardId); //BoardName 으로 해야하나 ?

    List<Post> findByUserUserId/*AndDeletedAtIsNull*/(Long userId); // userId 로 해도 되지않을까 ? 특정회원의 작성 게시글 조회 느낌으로
    //Id 밑에 밑줄은 user 엔티티안에 userId Id로 바꾸면 정상작동될듯?

    // 검색기능 : 제목 또는 내용이 포함된??
    List<Post> findByTitleOrContent (String title, String content);

    //페이징 (게시글 안에 있는 댓글 페이징 찾아보기 )
    Page<Post> findBy/*DeletedAtIsNull*/(Pageable pageable);

    //페이징 관리자
    //Page<Post> findAll(Pageable pageable);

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
