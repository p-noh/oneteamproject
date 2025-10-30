package com.example.oneteamproject.domain.admin.service;

import com.example.oneteamproject.domain.admin.dto.AdminPostDetailDTO;
import com.example.oneteamproject.domain.admin.dto.AdminPostSummaryDTO;
import com.example.oneteamproject.domain.post.entity.Post;
import com.example.oneteamproject.domain.post.entity.PostImage;
import com.example.oneteamproject.domain.post.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminPostService {

    private final PostRepository postRepository;

    // 삭제 포함 전체 목록
    @Transactional(readOnly = true)
    public Page<AdminPostSummaryDTO> getPosts(Pageable pageable) {
        Page<Post> page = postRepository.findAll(pageable);
        return page.map(this::toSummary);
    }

    // 목록 조회 (삭제/활성 따로)
    @Transactional(readOnly = true)
    public Page<AdminPostSummaryDTO> findPosts(Boolean onlyDeleted, Long boardId, Pageable pageable) {
        Page<Post> page;

        if (boardId != null) {
            if (onlyDeleted == null) {
                page = postRepository.findByBoard_Id(boardId, pageable);
            } else if (onlyDeleted) {
                page = postRepository.findByBoard_IdAndDeletedAtIsNotNull(boardId, pageable);
            } else {
                page = postRepository.findByBoard_IdAndDeletedAtIsNull(boardId, pageable);
            }
        } else {
            page = onlyDeleted == null
                    ? postRepository.findAll(pageable)
                    : onlyDeleted
                    ? postRepository.findByDeletedAtIsNotNull(pageable)
                    : postRepository.findByDeletedAtIsNull(pageable);
        }

        return page.map(this::toSummary);
    }
    // 단건 조회 (삭제 포함)
    @Transactional(readOnly = true)
    public AdminPostDetailDTO findPostById(Long id) {
        Post p = postRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("게시글을 찾을 수 없습니다."));
        return this.toDetail(p);
    }

    /** 단건 삭제 */
    public void deletePost(Long id) {
        Post p = postRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("게시글을 찾을 수 없습니다."));
        if (p.getDeletedAt() == null) {
            p.delete();
        }
    }

    // TODO : 벌크 삭제
    public void deletePosts(List<Long> ids) {
        List<Post> posts = postRepository.findAllById(ids);
        posts.forEach(p -> {
            if (p.getDeletedAt() == null) p.delete();
        });
    }



    // 검색
    @Transactional(readOnly = true)
    public Page<AdminPostSummaryDTO> searchPosts(String keyword, String type, Boolean onlyDeleted, Long boardId, Pageable pageable) {
        Page<Post> page;

        boolean searchByAuthor = "author".equalsIgnoreCase(type);
        if (searchByAuthor) {
            if (onlyDeleted == null) {
                page = postRepository.findByUser_NickNameContainingIgnoreCase(keyword, pageable);
            } else if (onlyDeleted) {
                page = postRepository.findByUser_NickNameContainingIgnoreCaseAndDeletedAtIsNotNull(keyword, pageable);
            } else {
                page = postRepository.findByUser_NickNameContainingIgnoreCaseAndDeletedAtIsNull(keyword, pageable);
            }
        } else {
            if (onlyDeleted == null) {
                page = postRepository.findByTitleContainingIgnoreCase(keyword, pageable);
            } else if (onlyDeleted) {
                page = postRepository.findByTitleContainingIgnoreCaseAndDeletedAtIsNotNull(keyword, pageable);
            } else {
                page = postRepository.findByTitleContainingIgnoreCaseAndDeletedAtIsNull(keyword, pageable);
            }
        }

        return page.map(this::toSummary);
    }


    private AdminPostSummaryDTO toSummary(Post p) {
        return AdminPostSummaryDTO.builder()
                .postId(p.getId())
                .boardId(p.getBoard().getId())
                .boardName(p.getBoard().getBoardName())
                .userId(p.getUser().getId())
                .nickName(p.getUser().getNickName())
                .title(p.getTitle())
                .rating(p.getRating())
                .createdAt(p.getCreatedAt())
                .deletedAt(p.getDeletedAt())
                .build();
    }

    private AdminPostDetailDTO toDetail(Post p) {
        List<String> images = new ArrayList<>();
        if (p.getImages() != null) {
            images = p.getImages().stream()
                    .map(PostImage::getFilePath)
                    .collect(Collectors.toList());
        }

        return AdminPostDetailDTO.builder()
                .postId(p.getId())
                .boardId(p.getBoard().getId())
                .boardName(p.getBoard().getBoardName())
                .userId(p.getUser().getId())
                .nickName(p.getUser().getNickName())
                .title(p.getTitle())
                .content(p.getContent())
/*                .productName(p.getProductName())
                .productBrand(p.getProductBrand())*/
                .rating(p.getRating())
                .images(images)
                .createdAt(p.getCreatedAt())
                .deletedAt(p.getDeletedAt())
                .build();
    }
}