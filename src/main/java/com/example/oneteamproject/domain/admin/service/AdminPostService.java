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

    /**
     * 목록: 삭제 포함/삭제만 토글. 레포에 Page 쿼리가 없어서 List -> PageImpl로 감싼다.
     * 성능 깔끔히 하려면 레포에 Page 메서드 추가하면 좋지만, 지금은 "최소 변경" 원칙.
     */
    @Transactional(readOnly = true)
    public Page<AdminPostSummaryDTO> findPosts(boolean onlyDeleted, Pageable pageable) {
        List<Post> raw = onlyDeleted
                ? postRepository.findDeletedPosts()
                : postRepository.findAllIncludingDeleted();

        // onlyDeleted=false이면 전체 포함인데, 사용자 목록과 달리 관리자니까 전부 보여주는 게 맞다.
        // 필요하면 여기서 필터링 추가.

        List<AdminPostSummaryDTO> mapped = raw.stream()
                .map(this::toSummary)
                .toList();

        return toPage(mapped, pageable);
    }

    @Transactional(readOnly = true)
    public AdminPostDetailDTO findOne(Long id) {
        Post p = postRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("게시글을 찾을 수 없습니다."));
        return toDetail(p);
    }

    /** 소프트 삭제: 멱등 처리 */
    public void softDelete(Long id) {
        Post p = postRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("게시글을 찾을 수 없습니다."));
        if (p.getDeletedAt() == null) {
            p.delete(); // BaseTimeEntity의 delete()
        }
    }
/*
    *//** 복구: 멱등 처리 *//*
    public void restore(Long id) {
        Post p = postRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("게시글을 찾을 수 없습니다."));
        if (p.getDeletedAt() != null) {
            // 이름 충돌 같은 도메인 제약은 게시판과 달리 여기선 없음. 필요하면 추가.
            p.restore();
        }
    }
    */
    private Page<AdminPostSummaryDTO> toPage(List<AdminPostSummaryDTO> list, Pageable pageable) {
        int page = pageable.getPageNumber();
        int size = pageable.getPageSize();

        int from = Math.min(page * size, list.size());
        int to = Math.min(from + size, list.size());

        List<AdminPostSummaryDTO> sub = from > to ? List.of() : list.subList(from, to);

        // 기본 정렬 없으면 createdAt desc 같은 건 DB에서 처리해야 하는데,
        // 지금은 레포가 List만 주므로 여기서 굳이 정렬은 안 건든다.
        return new PageImpl<>(sub, pageable, list.size());
    }

    private AdminPostSummaryDTO toSummary(Post p) {
        return AdminPostSummaryDTO.builder()
                .postId(p.getId())
                .boardId(p.getBoard().getId())
                .boardName(p.getBoard().getBoardName())
                .authorId(p.getUser().getId())
                .authorNick(p.getUser().getNickName())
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
                .authorId(p.getUser().getId())
                .authorNick(p.getUser().getNickName())
                .title(p.getTitle())
                .content(p.getContent())
                .productName(p.getProductName())
                .productBrand(p.getProductBrand())
                .rating(p.getRating())
                .images(images)
                .createdAt(p.getCreatedAt())
                .deletedAt(p.getDeletedAt())
                .build();
    }
}