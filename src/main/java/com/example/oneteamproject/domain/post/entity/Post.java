package com.example.oneteamproject.domain.post.entity;

import com.example.oneteamproject.domain.board.entity.Board;
import com.example.oneteamproject.domain.comment.entity.Comment;
import com.example.oneteamproject.domain.user.entity.User;
import com.example.oneteamproject.global.common.BaseTimeEntity;
import jakarta.persistence.*;
import jakarta.persistence.CascadeType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.SQLRestriction;


import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "posts")
@Getter
@Setter
@NoArgsConstructor
//@SQLRestriction("deleted_at IS NULL")
public class Post extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "작성자는 필수입니다.")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "board_id", nullable = false)
    @NotNull(message = "게시판 정보는 필수입니다.")
    private Board board;

    @Column(nullable = false, length = 255)
    @NotBlank(message = "제목을 입력해 주세요.")
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    @Lob  //대용량 데이터를 저장할때 쓰는 어노테이션
    @NotBlank(message = "내용을 입력해 주세요.")
    private String content;

    //@Column(nullable = false, length = 100)
    //@NotBlank(message = "제품명은 필수 입니다.")
    //private String productName;

    //@Column(nullable = false, length = 100)
    //@NotBlank(message = "브랜드명은 필수 입니다.")
    //private String productBrand;

    @Column(nullable = false)
    @Min(value = 0)
    @Max(value = 5)
    @NotNull(message = "별점을 정해주세요.") // 숫자기 때문에 NotNull 사용
    private Integer rating;


    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, fetch = FetchType.EAGER) //orphanRemoval 게시글 삭제시 댓글도 삭제
    private List<Comment> comments;

    public void addComment(Comment comment) {
        comments.add(comment);       // 게시글 컬렉션에 추가
        comment.setPost(this);       // 댓글에 게시글 정보 세팅
    }
    /* 기록이 남게 하려면 remove 편의성 불가
    public void removeComment(Comment comment) {
        comments.remove(comment);
        comment.setPost(null);       // 댓글에서 게시글 참조 제거
    }
    */
    @OneToMany(mappedBy = "post" ,cascade = CascadeType.ALL) //사용하면 Post 와 별개의 테이블 post_image 테이블에 저장된다 (이미지가 아니고 이미지 경로가)
    private List<PostImage> images = new ArrayList<>();

    public void addImage(PostImage image) {
        images.add(image);
        image.setPost(this);
    }


    /*public void clearImages() {
        if (this.images != null) {
            this.images.clear();
        }
    }*/
}

/*
클라이언트
이권  1~10번 게시글 작성자
길동 11~20번 게시글 작성자
Controller                                                 //Principal 로그인한 사용자를 가져오는 키워드
@DeleteMapping("/{id}")                           //로그인한 사용자의 정보 CustomUserDetails 에서 튀어나온다
public void softDeleteUser(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails user) {
    service.softDeleteUser(id, user.getId()); user.getRole()   //user.getId() 자리에 user넣으면 다음 96번 으로
}

Service
@Transactional
public void softDeleteUser(Long id, Long userId) {   //CustomUserDetails user 102번 userId에 user 가들어가면서 111번 주석 구간으로 이동
    //1. 게시글 조회
    Post post = postRepository.findById(id).
        //orE 이거 완성시켜

    //2. 작성자 확인
    validateAuthor(post, userId);  //userId가 if 문에서 조건이 맞지 않으면 3.softDelete 구간 전부 사라지고 throw 발동

    //3. softDelete
    //post.setDeleteAt(LocalDateTime.now()); //아래 주석과 같은 결과 방법은 두가지
    post.Delete();
    postRepository.save(post);
}

private void validateAuthor(Post post, Long userId){
    //if(!post.getUserId().equals(userId) &&  user.getRole().equals("ROLE_ADMIN")){
    if(!post.getUserId().equals(userId) && admin check ){
        throw new SecurityException("본인만 게시글을 삭제 할수 있습니다.");
    }
}
 */