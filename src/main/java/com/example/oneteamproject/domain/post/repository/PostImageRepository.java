package com.example.oneteamproject.domain.post.repository;

import com.example.oneteamproject.domain.post.entity.PostImage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostImageRepository extends JpaRepository<PostImage, Long> {
}
