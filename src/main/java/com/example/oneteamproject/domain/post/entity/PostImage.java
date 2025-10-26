package com.example.oneteamproject.domain.post.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "post_images")
@NoArgsConstructor
public class PostImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 유효성 코치님소환 255 회색인 부분이랑 경로인데 작성을 하게 하나 ? 이런부분
    @NotBlank(message = "") //경로를 작성하게 하나요? 첨부파일인데 어떤식으로 해야할까요
    @Column(nullable = false, length = 255) //이거 크기 제한걸어두나요 ?
    private String filePath;

    @NotBlank(message = "") //첨부파일에 이름정해주는것도 Not null 일까요
    @Column(nullable = false)
    private String fileName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false,name ="post_Id")
    private Post post;


    public void setPost(Post post) {
        this.post = post;
        if (!post.getImages().contains(this)) {
            post.getImages().add(this);
        }
    }
}
