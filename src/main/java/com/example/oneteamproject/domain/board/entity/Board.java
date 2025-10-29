package com.example.oneteamproject.domain.board.entity;

import com.example.oneteamproject.domain.post.entity.Post;
import com.example.oneteamproject.global.common.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLRestriction;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="boards")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
//@SQLRestriction("deleted_at IS NULL")
public class Board extends BaseTimeEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String boardName;


    @OneToMany(mappedBy = "board", cascade = CascadeType.ALL)
    private List<Post> posts = new ArrayList<>();

    public void update(String boardName) {
        this.boardName = boardName;
    }

    /*
    public void deleteCascade() {
        this.delete();
        posts.forEach(Post::deleteCascade);
    }
    */
}
