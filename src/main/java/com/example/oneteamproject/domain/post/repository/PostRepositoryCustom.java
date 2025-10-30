package com.example.oneteamproject.domain.post.repository;

import com.example.oneteamproject.domain.post.dto.PostMainDto;
import com.example.oneteamproject.domain.post.dto.PostSearchCondition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PostRepositoryCustom {
    Page<PostMainDto> searchPosts(PostSearchCondition condition, Pageable pageable);
}