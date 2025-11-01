package com.example.oneteamproject.domain.post.controller;

import com.example.oneteamproject.domain.post.dto.PostDetailDto;
import com.example.oneteamproject.domain.post.dto.PostMainDto;
import com.example.oneteamproject.domain.post.dto.PostRequestDto;
import com.example.oneteamproject.domain.post.dto.PostResponseDto;
import com.example.oneteamproject.domain.post.entity.Post;
import com.example.oneteamproject.domain.post.mapper.PostMapper;
import com.example.oneteamproject.domain.post.service.PostService;
import com.example.oneteamproject.domain.user.entity.User;
import com.example.oneteamproject.global.common.ApiResponse;
import com.example.oneteamproject.global.common.PagePayload;
import com.example.oneteamproject.global.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;
    private final PostMapper postMapper;


    // 별점순 게시글 조회
    @GetMapping("/rating")
    public ApiResponse<PagePayload<PostMainDto>> getPostsByRating(Pageable pageable) {
        Page<PostMainDto> page = postService.getPostsByRating(pageable);
        return ApiResponse.ok(PagePayload.from(page));
    }

    // 게시판별 게시글 조회
    @GetMapping("/board/{boardId}")
    public ApiResponse<PagePayload<PostMainDto>> getPostsByBoard(@PathVariable Long boardId, Pageable pageable) {
        Page<PostMainDto> page = postService.getPostsByBoard(boardId, pageable);
        return ApiResponse.ok(PagePayload.from(page));
    }

    // 유저별 게시글 조회
    @GetMapping("/user/{nickname}")
    public ApiResponse<PagePayload<PostMainDto>> getPostsByUserNickname(@PathVariable String nickname, Pageable pageable) {
        Page<PostMainDto> page = postService.getPostsByUserNickname(nickname, pageable);
        return ApiResponse.ok(PagePayload.from(page));
    }

    // 전체 게시글 목록
    @GetMapping
    public ApiResponse<PagePayload<PostMainDto>> getAllPosts(Pageable pageable){
        Page<PostMainDto> page = null; //postService.getAllPosts(pageable);
        return ApiResponse.ok(PagePayload.from(page));
    }

    // 단건 상세 + 댓글 페이지 포함
    @GetMapping("/{id}")
    public ApiResponse<PostDetailDto> getPostById(
            @PathVariable Long id,
            /*Pageable pageable,*/ // 댓글 5개씩 페이징
            @AuthenticationPrincipal CustomUserDetails customUserDetails) {
        String currentUserNickName = customUserDetails.getNickName();
        PostDetailDto dto = postService.getPostDetail(id, /*pageable,*/ currentUserNickName);
        return ApiResponse.ok(dto);
    }

    // @valid + BlindingResult 로 검증 필요
    // 생성
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<PostResponseDto> createPost(
            @RequestPart("post") PostRequestDto dto,
            @RequestPart(value = "images", required = false) List<MultipartFile> images,
            @AuthenticationPrincipal CustomUserDetails customUserDetails
    ) {
        // 이미지 DTO에 추가
        //dto.setImages(images);
        // 게시글 생성
        // User 객체 가져오기
        User loginUser = customUserDetails.getUser();

        Post post = postService.createPost(dto, images, loginUser);

        return ApiResponse.ok(postMapper.postTOPostResponseDto(post));
    }

    // 수정
    @PostMapping(path = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<PostResponseDto> updatePost(
            @PathVariable Long id,
            @RequestPart("post") PostRequestDto dto,
            @RequestPart(value = "images", required = false) List<MultipartFile> images,
            @RequestParam("userId") Long userId // 추후 시큐리티로 대체
    ) {
        //dto.setImages(images);
        Post post = postService.updatePost(id, dto, images,userId);
        return ApiResponse.ok(postMapper.postTOPostResponseDto(post));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deletePost(@PathVariable Long id, @RequestParam("userId") Long userId) {
        postService.deletePost(id, userId);
        return ApiResponse.ok();
    }
}
