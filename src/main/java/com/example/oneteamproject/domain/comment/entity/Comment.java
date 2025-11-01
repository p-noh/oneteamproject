package com.example.oneteamproject.domain.comment.entity;

import com.example.oneteamproject.domain.post.entity.Post;

import com.example.oneteamproject.domain.user.entity.User;
import com.example.oneteamproject.global.common.BaseTimeEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name ="comments")
@Getter @Setter
@NoArgsConstructor
@SQLRestriction("deleted_at IS NULL")
public class Comment extends BaseTimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "댓글을 작성해 주세요.")
    @Lob
    @Column(nullable = false, columnDefinition = "TEXT")
    private String commentContent;

    //private String nickName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "작성자를 작성해주세요.")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    //@NotNull(message = "게시글명을 작성해주세요.")
    private Post post;

    public String getNickName() {
        return user != null ? user.getNickName() : null;
    }

    public void addPost(Post post) {
        this.post = post;
        if (post != null && !post.getComments().contains(this)) {
            post.getComments().add(this);
        }
    }
    public void addUser(User user) {
        this.user = user;
        //user.getCom
    }
    /*
    public void softDelete(){
        this.deletedAt= LocalDateTime.now();
    }
    */
}
