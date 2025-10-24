package com.example.oneteamproject.domain.post.entity;

import com.example.oneteamproject.domain.comment.entity.Comment;
import jakarta.persistence.*;
import jakarta.persistence.CascadeType;
import lombok.*;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.Where;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "posts")
@Getter
@Setter
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long postId;

    @Setter(AccessLevel.NONE)
    @Column(nullable = false)
    private Long userId;

    @Setter(AccessLevel.NONE)
    @Column(nullable = false)
    private Long boardId;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String postContent;

    @Column(nullable = false, length = 100)
    private String postName;

    @Column(nullable = false, length = 100)
    private String productBrand;

    @Column(nullable = false)
    private Integer rating;

    @Setter(AccessLevel.NONE)
    private LocalDateTime createdAt;   //공통 엔티티로    //간다면 extends 해줘야함

    private LocalDateTime updatedAt;   //공통

    @Setter(AccessLevel.NONE)
    private LocalDateTime deletedAt;   //공통

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true) //orphanRemoval 게시글 삭제시 댓글도 삭제
    private List<Comment> comments=new ArrayList<>();

}
