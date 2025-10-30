package com.example.oneteamproject.domain.user.service;

import com.example.oneteamproject.domain.comment.dto.UserCommentListDto;
import com.example.oneteamproject.domain.comment.entity.Comment;
import com.example.oneteamproject.domain.comment.repository.CommentRepository;
import com.example.oneteamproject.domain.post.dto.UserPostListDto;
import com.example.oneteamproject.domain.post.entity.Post;
import com.example.oneteamproject.domain.post.repository.PostRepository;
import com.example.oneteamproject.domain.user.dto.UserPasswordUpdateRequest;
import com.example.oneteamproject.domain.user.dto.UserProfileResponse;
import com.example.oneteamproject.domain.user.dto.UserProfileUpdateRequest;
import com.example.oneteamproject.domain.user.entity.User;
import com.example.oneteamproject.domain.user.mapper.UserMapper;
import com.example.oneteamproject.domain.user.repository.UserRepository;
import com.example.oneteamproject.global.exception.BusinessException;
import com.example.oneteamproject.global.exception.ErrorCode;
import com.example.oneteamproject.global.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

import net.coobird.thumbnailator.Thumbnails;
import java.io.FileOutputStream;

@Service
@RequiredArgsConstructor
@Slf4j  // SLF4J를 사용한 로깅
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    private final String uploadDir = "C:/Users/박진현/java_pra/ideaProjects/uploads/";
    private static final int THUMBNAIL_WIDTH = 40;
    private static final int THUMBNAIL_HEIGHT = 40;
    private static final String THUMBNAIL_PREFIX = "thumb_";

    private User findUserFromUserDetails(CustomUserDetails userDetails) {
        log.info("Attempting to find user with ID: {}", userDetails.getUserId());
        return userRepository.findById(userDetails.getUserId())
                .orElseThrow(() -> {
                    log.error("User with ID {} not found", userDetails.getUserId());
                    return new BusinessException(ErrorCode.NOT_FOUND);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getMyProfile(CustomUserDetails userDetails) {
        log.info("Retrieving profile for user ID: {}", userDetails.getUserId());
        User user = findUserFromUserDetails(userDetails);
        return userMapper.toUserProfileResponse(user);
    }

    @Override
    @Transactional
    public void updateUserProfile(CustomUserDetails userDetails, UserProfileUpdateRequest request, MultipartFile profileImageFile) {
        log.info("Updating profile for user ID: {}", userDetails.getUserId());
        User user = findUserFromUserDetails(userDetails);

        boolean nicknameChanged = request.getNickName() != null && !request.getNickName().equals(user.getNickName());
        if (nicknameChanged && userRepository.existsByNickName(request.getNickName())) {
            log.warn("Nickname {} already exists for user ID: {}", request.getNickName(), userDetails.getUserId());
            throw new BusinessException(ErrorCode.CONFLICT);
        }
        if (request.getNickName() != null) {
            log.info("Changing nickname to {}", request.getNickName());
            user.changeNickName(request.getNickName());
        }

        if (profileImageFile != null && !profileImageFile.isEmpty()) {
            log.info("New profile image file detected for user {}. Processing.", userDetails.getUserId());

            String oldImageWebPath = user.getProfileImage();

            String newImageWebPath = saveFile(profileImageFile);

            user.changeProfileImage(newImageWebPath);
            log.info("Updated profile image for user {} to {}", userDetails.getUserId(), newImageWebPath);

            deleteFile(oldImageWebPath);
        }

        user.changeSkinType(request.getSkinType());
        user.changeGender(request.getGender());
    }

    private String saveFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        createUploadDirectoryIfNotExists();

        String originalFilename = file.getOriginalFilename();
        String fileExtension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            fileExtension = originalFilename.substring(originalFilename.lastIndexOf(".")); // .jpg, .png 등
        }
        String storedFilename = UUID.randomUUID().toString() + fileExtension;

        String fullPath = uploadDir + storedFilename;
        String thumbPath = uploadDir + THUMBNAIL_PREFIX + storedFilename;
        try {
            File originalFile = new File(fullPath);
            file.transferTo(originalFile);
        } catch (IOException e) {
            log.error("Failed to store file: {}", fullPath, e);

            throw new BusinessException(ErrorCode.FILE_OPERATION_FAILED);
        }

        return storedFilename;
    }

    private void deleteFile(String webPath) {
        if (webPath == null || webPath.isBlank() || !webPath.startsWith("/uploads/")) {
            return; // 관리 대상 파일이 아님
        }

        try {
            String originalFilename = webPath.substring("/uploads/".length());
            String originalFullPath = uploadDir + originalFilename;
            deleteFileByPath(originalFullPath, "original");

            String thumbFilename = THUMBNAIL_PREFIX + originalFilename;
            String thumbFullPath = uploadDir + thumbFilename;
            deleteFileByPath(thumbFullPath, "thumbnail");

        } catch (Exception e) {
            log.error("Error deleting old files for webPath: {}", webPath, e);
        }
    }

    private void deleteFileByPath(String fullPath, String fileType) {
        File file = new File(fullPath);
        if (file.exists()) {
            if (file.delete()) {
                log.info("Deleted old {} image: {}", fileType, fullPath);
            } else {
                log.warn("Could not delete old {} image: {}", fileType, fullPath);
            }
        }
    }

    private void createUploadDirectoryIfNotExists() {
        try {
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
                log.info("Created upload directory: {}", uploadDir);
            }
        } catch (Exception e) {
            log.error("Could not create upload directory: {}", uploadDir, e);

            throw new BusinessException(ErrorCode.FILE_OPERATION_FAILED);
        }
    }


    @Override
    @Transactional
    public void updateMyPassword(Long userId, UserPasswordUpdateRequest request) {
        log.info("Updating password for user ID: {}", userId);
        User me = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.error("User with ID {} not found", userId);
                    return new BusinessException(ErrorCode.NOT_FOUND);
                });

        if (!passwordEncoder.matches(request.currentPassword(), me.getPassword())) {
            log.warn("Incorrect current password provided for user ID: {}", userId);
            throw new BusinessException(ErrorCode.CONFLICT);
        }
        me.updatePassword(passwordEncoder.encode(request.newPassword()));
        log.info("Password updated for user ID: {}", userId);
    }

    @Override
    @Transactional
    public void withdrawUser(CustomUserDetails userDetails, String currentPassword) {
        log.info("Processing withdrawal for user ID: {}", userDetails.getUserId());
        User user = findUserFromUserDetails(userDetails);
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            log.warn("Incorrect current password provided for withdrawal by user ID: {}", userDetails.getUserId());
            throw new BusinessException(ErrorCode.CONFLICT);
        }
        user.withdraw();
        log.info("User ID: {} has successfully withdrawn", userDetails.getUserId());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserPostListDto> getMyPosts(CustomUserDetails userDetails,
                                            Pageable pageable,
                                            String searchType,
                                            String keyword,
                                            Integer rating) {
        log.info("Fetching posts for user ID: {} with searchType: {}, keyword: {}, rating: {}",
                userDetails.getUserId(), searchType, keyword, rating);

        Long uid = userDetails.getUserId();
        Page<Post> page;
        boolean hasKeyword = (keyword != null && !keyword.isBlank());

        if ("title".equalsIgnoreCase(searchType) && hasKeyword) {
            page = postRepository.findByUser_IdAndTitleContainingAndDeletedAtIsNull(uid, keyword, pageable);
        } else if ("board".equalsIgnoreCase(searchType) && hasKeyword) {
            page = postRepository.findByUser_IdAndBoard_BoardNameContainingAndDeletedAtIsNull(uid, keyword, pageable);
        } else if ("rating".equalsIgnoreCase(searchType) && rating != null) {
            page = postRepository.findByUser_IdAndRatingAndDeletedAtIsNull(uid, rating, pageable);
        } else {
            page = postRepository.findByUser_IdAndDeletedAtIsNull(uid, pageable);
        }

        log.info("Found {} posts for user ID: {}", page.getTotalElements(), userDetails.getUserId());
        return page.map(post -> UserPostListDto.builder()
                .postId(post.getId())
                .title(post.getTitle())
                .boardName(post.getBoard().getBoardName())
                .createdAt(post.getCreatedAt())
                .rating(post.getRating())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserCommentListDto> getMyComments(CustomUserDetails userDetails,
                                                  Pageable pageable,
                                                  String searchType,
                                                  String keyword) {

        log.info("Fetching comments for user ID: {} with searchType: {}, keyword: {}",
                userDetails.getUserId(), searchType, keyword);

        Long uid = userDetails.getUserId();
        Page<Comment> page; // [수정] Comment 엔티티로 변경
        boolean hasKeyword = (keyword != null && !keyword.isBlank());

        if ("content".equalsIgnoreCase(searchType) && hasKeyword) {
            page = commentRepository.findByUser_IdAndCommentContentContainingAndDeletedAtIsNull(uid, keyword, pageable);
        } else if ("postTitle".equalsIgnoreCase(searchType) && hasKeyword) {
            page = commentRepository.findByUser_IdAndPost_TitleContainingAndDeletedAtIsNull(uid, keyword, pageable);
        } else {
            page = commentRepository.findByUser_IdAndDeletedAtIsNull(uid, pageable);
        }

        return page.map(c -> UserCommentListDto.builder()
                .commentId(c.getId())
                .postId(c.getPost().getId())
                .postTitle(c.getPost().getTitle())
                .commentContent(c.getCommentContent())
                .createdAt(c.getCreatedAt())
                .build());
    }

    @Override
    @Transactional
    public void processLoginSuccess(String email) {
        log.info("Processing login success for email: {}", email);
        userRepository.findByEmail(email).ifPresent(user -> {
            user.updateLastLoginDate();
            userRepository.save(user);
            log.info("Updated last login date for user with email: {}", email);
        });
    }
}