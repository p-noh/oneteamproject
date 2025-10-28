package com.example.oneteamproject.domain.admin.service;

import com.example.oneteamproject.domain.comment.entity.Comment;
import com.example.oneteamproject.domain.comment.repository.CommentRepository;
import com.example.oneteamproject.domain.post.entity.Post;
import com.example.oneteamproject.domain.post.repository.PostRepository;
import com.example.oneteamproject.domain.user.entity.User;
import com.example.oneteamproject.domain.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class AdminCommentServiceTest {

    @Autowired
    private AdminCommentService adminCommentService;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PostRepository postRepository;

    private Comment comment;

    @BeforeEach
    void setUp() {
        // 1. 테스트용 유저, 게시글 만들기
        User user = User.builder()
                .email("test@test.com")
                .password("1234")
                .nickName("테스트유저")
                .build();
        userRepository.save(user);

        Post post = Post.builder()
                .title("테스트 게시글")
                .content("내용")
                .user(user)
                .build();
        postRepository.save(post);

        // 2. 테스트용 댓글 저장
        comment = Comment.builder()
                .user(user)
                .post(post)
                .commentContent("테스트 댓글")
                .build();
        commentRepository.save(comment);
    }

    @Test
    void softDelete_삭제시간_생성됨() {
        adminCommentService.softDelete(comment.getId());
        Comment deleted = commentRepository.findById(comment.getId())
                .orElseThrow(() -> new IllegalStateException("댓글 없음"));
        assertThat(deleted.getDeletedAt()).isNotNull();
    }

    @Test
    void list_삭제된_댓글만_조회됨() {
        comment.delete();
        commentRepository.save(comment);

        var page = adminCommentService.list(null, null, true, PageRequest.of(0, 10));

        assertThat(page.getContent()).isNotEmpty();
        assertThat(page.getContent().get(0).getDeletedAt()).isNotNull();
    }
}
