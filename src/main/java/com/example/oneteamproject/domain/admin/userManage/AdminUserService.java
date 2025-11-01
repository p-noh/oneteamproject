package com.example.oneteamproject.domain.admin.userManage;

import com.example.oneteamproject.domain.comment.entity.Comment;
import com.example.oneteamproject.domain.comment.repository.CommentRepository;
import com.example.oneteamproject.domain.post.entity.Post;
import com.example.oneteamproject.domain.post.repository.PostRepository;
import com.example.oneteamproject.domain.user.UserStatus;
import com.example.oneteamproject.domain.user.entity.User;
import com.example.oneteamproject.domain.user.repository.UserRepository;
import com.example.oneteamproject.global.exception.BusinessException;
import com.example.oneteamproject.global.exception.ErrorCode;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AdminUserService {
    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;

    /**
     * 회원 목록 조회
     * excludeWithdrawal=true → 탈퇴 제외 회원만
     * excludeWithdrawal=false → 탈퇴 회원만
     */
    @Transactional(readOnly = true)
    public Page<AdminUserSummaryDTO> listUsers(Boolean excludeWithdrawal, String searchType, String keyword, Pageable pageable) {
        Page<User> page;
        boolean hasKeyword = keyword != null && !keyword.isBlank();

        if(excludeWithdrawal == null){
            if ("email".equalsIgnoreCase(searchType) && hasKeyword) {
                page = userRepository.findByEmailContainingIgnoreCase(keyword, pageable);
            } else if ("nickName".equalsIgnoreCase(searchType) && hasKeyword) {
                page = userRepository.findByNickNameContainingIgnoreCase(keyword, pageable);
            } else if ("userName".equalsIgnoreCase(searchType) && hasKeyword) {
                page = userRepository.findByUserNameContainingIgnoreCase(keyword, pageable);
            } else {
                page = userRepository.findAll(pageable);
            }
        } else if(excludeWithdrawal){
            if ("email".equalsIgnoreCase(searchType) && hasKeyword) {
                page = userRepository.findByEmailContainingIgnoreCaseAndDeletedAtIsNull(keyword, pageable);
            } else if ("nickName".equalsIgnoreCase(searchType) && hasKeyword) {
                page = userRepository.findByNickNameContainingIgnoreCaseAndDeletedAtIsNull(keyword, pageable);
            } else if ("userName".equalsIgnoreCase(searchType) && hasKeyword) {
                page = userRepository.findByUserNameContainingIgnoreCaseAndDeletedAtIsNull(keyword, pageable);
            } else {
                page = userRepository.findByDeletedAtIsNull(pageable);
            }
        } else {
            if ("email".equalsIgnoreCase(searchType) && hasKeyword) {
                page = userRepository.findByEmailContainingIgnoreCaseAndDeletedAtIsNotNull(keyword, pageable);
            } else if ("nickName".equalsIgnoreCase(searchType) && hasKeyword) {
                page = userRepository.findByNickNameContainingIgnoreCaseAndDeletedAtIsNotNull(keyword, pageable);
            } else if ("userName".equalsIgnoreCase(searchType) && hasKeyword) {
                page = userRepository.findByUserNameContainingIgnoreCaseAndDeletedAtIsNotNull(keyword, pageable);
            } else {
                page = userRepository.findByDeletedAtIsNotNull(pageable);
            }
        }
        return page.map(this::toSummaryDTO);
    }

    // 회원 상세 조회
    @Transactional(readOnly = true)
    public AdminUserDetailDTO getUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("회원을 찾을 수 없습니다."));
        return toDetailDTO(user);
    }
/*

    // 회원 상태 변경 (활성 / 정지 / 탈퇴)
    public AdminUserDetailDTO updateUser(Long id, AdminUserRequestDTO dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("회원을 찾을 수 없습니다."));
        UserStatus curr = user.getUserStatus();
        UserStatus newStatus = dto.getUserStatus();
        if(curr == UserStatus.WITHDRAWN){
            throw new BusinessException(ErrorCode.CONFLICT, "탈퇴한 회원의 상태는 변경할 수 없습니다.");
        }
        if(curr == newStatus) {
            throw new IllegalStateException("이미 "+newStatus+"상태 입니다.");
        }
        user.changeUserStatus(dto.getUserStatus());
        if (dto.getUserStatus() == UserStatus.WITHDRAWN) {
            user.delete(); // soft delete 시점은 "탈퇴로 바뀔 때"
        }
        return toDetailDTO(user);
    }

*/
/*

    // 삭제(탈퇴)
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("회원을 찾을 수 없습니다."));
        user.delete();
    }
*/
    // 회원 작성 글 조회
    @Transactional(readOnly = true)
    public Page<AdminUserPostDTO> getUserPosts(Long userId, Pageable pageable) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("회원을 찾을 수 없습니다."));
        Page<Post> page = postRepository.findByUser_Id(userId, pageable);
        return page.map(this::toPostDTO);
    }


    // 회원 작성 댓글 조회
    @Transactional(readOnly = true)
    public Page<AdminUserCommentDTO> getUserComments(Long userId, Pageable pageable) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("회원을 찾을 수 없습니다."));
        Page<Comment> page = commentRepository.findByUser_Id(userId, pageable);
        return page.map(this::toCommentDTO);
    }

    // 개별 회원 상태 변경
    public AdminUserDetailDTO updateUser(Long id, AdminUserRequestDTO dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("회원을 찾을 수 없습니다."));
        applyStatusChange(user, dto.getUserStatus());
        return toDetailDTO(user);
    }

    // 회원 상태 일괄 변경
    public void updateUserStatusBulk(AdminUserBulkUpdateRequest request) {
        List<Long> userIds = request.getUserIds();
        UserStatus newStatus = request.getStatus();

        if (userIds == null || userIds.isEmpty()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "선택된 회원이 없습니다.");
        }
        if (newStatus == null) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "변경할 상태가 지정되지 않았습니다.");
        }

        List<User> users = userRepository.findAllById(userIds);
        if (users.isEmpty()) {
            throw new EntityNotFoundException("해당 ID의 회원을 찾을 수 없습니다.");
        }

        for (User user : users) {
            try{
                applyStatusChange(user, request.getStatus());
            } catch (Exception e){
                log.warn("사용자 상태 변경 실패: id:{}, email:{}", user.getId(), user.getEmail(), e);
            }
        }
    }

    // 공통 상태 변경 로직
    private void applyStatusChange(User user, UserStatus newStatus) {
        UserStatus curr = user.getUserStatus();

        if (curr == UserStatus.WITHDRAWN) {
            throw new BusinessException(ErrorCode.CONFLICT, "탈퇴한 회원의 상태는 변경할 수 없습니다.");
        }
        if (curr == newStatus) {
            throw new IllegalStateException("이미 " + newStatus + " 상태입니다.");
        }
        if (newStatus == UserStatus.WITHDRAWN) {
            user.withdraw(); // delete까지 처리됨
        } else{
            user.changeUserStatus(newStatus);
        }
    }


    // DTO 변환 메서드들
    private AdminUserSummaryDTO toSummaryDTO(User user) {
        return AdminUserSummaryDTO.builder()
                .id(user.getId())
                .email(user.getEmail())
                .nickName(user.getNickName())
                .userName(user.getUserName())
                .userStatus(user.getUserStatus())
                .joinedAt(LocalDate.from(user.getCreatedAt()))
                .lastLoginAt(user.getLastLoginAt())
                .build();
    }

    private AdminUserDetailDTO toDetailDTO(User user) {
        return AdminUserDetailDTO.builder()
                .id(user.getId())
                .email(user.getEmail())
                .userName(user.getUserName())
                .nickName(user.getNickName())
                .userStatus(user.getUserStatus())
                .birthDate(user.getBirthDate())
                .joinedAt(LocalDate.from(user.getCreatedAt()))
                .lastLoginAt(user.getLastLoginAt())
                .profileThumbUrl(user.getProfileThumbUrl())
                .build();
    }

    private AdminUserPostDTO toPostDTO(Post post) {
        return AdminUserPostDTO.builder()
                .postId(post.getId())
                .title(post.getTitle())
                .boardName(post.getBoard().getBoardName())
                .createdAt(safeDate(post.getCreatedAt()))
                .deletedAt(safeDate(post.getDeletedAt()))
                .build();
    }


    private AdminUserCommentDTO toCommentDTO(Comment comment) {
        return AdminUserCommentDTO.builder()
                .commentId(comment.getId())
                .boardName(comment.getPost().getBoard().getBoardName())
                .postTitle(comment.getPost().getTitle())
                .content(comment.getCommentContent())
                .createdAt(safeDate(comment.getCreatedAt()))
                .deletedAt(safeDate(comment.getDeletedAt()))
                .build();
    }

    private LocalDate safeDate(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.toLocalDate() : null;
    }

}