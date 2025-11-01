package com.example.oneteamproject.global.config;

import com.example.oneteamproject.domain.user.Gender;
import com.example.oneteamproject.domain.user.RoleType;
import com.example.oneteamproject.domain.user.SkinType;
import com.example.oneteamproject.domain.user.entity.Role;
import com.example.oneteamproject.domain.user.entity.User;
import com.example.oneteamproject.domain.user.entity.UserRoleMapping;
import com.example.oneteamproject.domain.user.repository.RoleRepository;
import com.example.oneteamproject.domain.user.repository.UserRepository;
import com.example.oneteamproject.domain.user.repository.UserRoleMappingRepository;
import com.example.oneteamproject.domain.board.entity.Board;
import com.example.oneteamproject.domain.post.entity.Post;
import com.example.oneteamproject.domain.comment.entity.Comment;
import com.example.oneteamproject.domain.post.repository.PostRepository;
import com.example.oneteamproject.domain.post.repository.PostBoardRepository;
import com.example.oneteamproject.domain.comment.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Random;

@Slf4j
@Component
@Profile("local")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final UserRoleMappingRepository userRoleMappingRepository;
    private final PasswordEncoder passwordEncoder;

    private final PostBoardRepository boardRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("=== Local DataInitializer start ===");

        Role userRole = initializeRole(RoleType.ROLE_USER);
        Role adminRole = initializeRole(RoleType.ROLE_ADMIN);

        if (userRepository.count() > 0) {
            log.info("유저 존재 → 샘플 데이터 주입 생략");
            return;
        }

        // ✅ 샘플 유저 생성
        User admin = createUser("관리자", "admin", "admin@example.com", "password123", adminRole);
        User user1 = createUser("일반유저", "user1", "user1@example.com", "password123", userRole);
        User user2 = createUser("테스터", "user2", "user2@example.com", "password123", userRole);
        User user3 = createUser("홍길동", "hong", "hong@example.com", "password123", userRole);
        User user4 = createUser("김영희", "young", "young@example.com", "password123", userRole);
        User user5 = createUser("박철수", "chul", "chul@example.com", "password123", userRole);
        User user6 = createUser("이민지", "minji", "minji@example.com", "password123", userRole);
        User user7 = createUser("조은비", "eunbi", "eunbi@example.com", "password123", userRole);

        List<User> users = List.of(admin, user1, user2, user3, user4, user5, user6, user7);

        // ✅ 게시판 생성
        Board skincare = findOrCreateBoard("스킨케어");
        Board makeup = findOrCreateBoard("메이크업");
        Board bodycare = findOrCreateBoard("바디케어");
        Board haircare = findOrCreateBoard("헤어케어");
        Board fragrance = findOrCreateBoard("향수");
        Board cleansing = findOrCreateBoard("클렌징");
        Board sun = findOrCreateBoard("선크림");
        Board men = findOrCreateBoard("남성화장품");

        List<Board> boards = List.of(skincare, makeup, bodycare, haircare, fragrance, cleansing, sun, men);

        Random random = new Random();

        // ✅ 게시글 + 댓글 생성 (각 보드당 5개)
        for (Board board : boards) {
            for (int i = 1; i <= 5; i++) {
                User writer = users.get(random.nextInt(users.size()));
                int rating = random.nextInt(5) + 1;
                String title = board.getBoardName() + " 후기 " + i;
                String productName = "제품-" + i;
                String brand = "브랜드-" + (char) ('A' + random.nextInt(26));
                String content = board.getBoardName() + " 관련 제품 사용 후기입니다. 별점: " + rating;

                Post post = createPost(writer, board, title, productName, brand, rating, content);

                // 댓글 3개씩 추가
                for (int j = 1; j <= 3; j++) {
                    User commenter = users.get(random.nextInt(users.size()));
                    createComment(commenter, post, commenter.getNickName() + "의 댓글 " + j + ": 좋네요!");
                }
            }
        }

        log.info("=== 샘플 데이터 주입 완료 ===");
    }

    // ───────── Helper Methods ─────────

    private Role initializeRole(RoleType roleType) {
        return roleRepository.findByName(roleType)
                .orElseGet(() -> roleRepository.save(new Role(roleType)));
    }

    private User createUser(String userName, String nickName, String email, String rawPassword, Role role) {
        User user = User.builder()
                .userName(userName)
                .nickName(nickName)
                .email(email)
                .birthDate(LocalDate.now().minusYears(20 + new Random().nextInt(10)))
                .gender(Gender.values()[new Random().nextInt(Gender.values().length)])
                .skinType(SkinType.values()[new Random().nextInt(SkinType.values().length)])
                .build();

        user.updatePassword(passwordEncoder.encode(rawPassword));
        userRepository.save(user);

        UserRoleMapping mapping = new UserRoleMapping(user, role);
        userRoleMappingRepository.save(mapping);
        user.addUserRoleMapping(mapping);
        return user;
    }

    private Board findOrCreateBoard(String name) {
        return boardRepository.findByBoardName(name)
                .orElseGet(() -> boardRepository.save(Board.builder().boardName(name).build()));
    }

    private Post createPost(User author, Board board,
                            String title, String productName, String brand,
                            int rating, String content) {
        Post post = new Post();
        post.setUser(author);
        post.setBoard(board);
        post.setTitle(title);
        post.setContent(content);
        //post.setProductName(productName);
        //post.setProductBrand(brand);
        post.setRating(rating);
        return postRepository.save(post);
    }

    private void createComment(User writer, Post post, String text) {
        Comment comment = new Comment();
        comment.setUser(writer);
        comment.setPost(post);
//        comment.setNickName(writer.getNickName());
        comment.setCommentContent(text);
        commentRepository.save(comment);
    }
}