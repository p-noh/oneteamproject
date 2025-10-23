package com.example.oneteamproject.domain.post.repository;

import com.example.oneteamproject.domain.post.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PostRepository extends JpaRepository<Post,Long> {
    //회원 아이디별 조회 ,게시판별 조회 ,검색기능 , 정렬 (최신순 ,rating 순)  // 삭제 되지 않은걸로 매번 조회 하고싶을땐 @where 을 붙혀준다
                                                                        //QueryDSL ,jpa문법으로 쿼리 짜는법
    List<Post> findByUserIdIsDeletedFalse();

}
