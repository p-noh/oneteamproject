package com.example.oneteamproject.domain.post.controller;

import com.example.oneteamproject.domain.post.dto.PostDetailDto;
import com.example.oneteamproject.domain.post.dto.PostMainDto;
import com.example.oneteamproject.domain.post.dto.PostRequestDto;
import com.example.oneteamproject.domain.post.dto.PostResponseDto;
import com.example.oneteamproject.domain.post.entity.Post;
import com.example.oneteamproject.domain.post.mapper.PostMapper;
import com.example.oneteamproject.domain.post.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
    public Page<PostMainDto> getPostsByRating(Pageable pageable) {
        return postService.getPostsByRating(pageable);
    }

    // 게시판별 게시글 조회
    @GetMapping("/board/{boardId}")
    public Page<PostMainDto> getPostsByBoard(@PathVariable Long boardId, Pageable pageable) {
        return postService.getPostsByBoard(boardId, pageable);
    }

    // 유저별 게시글 조회
    @GetMapping("/user/{nickname}")
    public Page<PostMainDto> getPostsByUserNickname(@PathVariable String nickname, Pageable pageable) {
        return postService.getPostsByUserNickname(nickname, pageable);
    }

    @GetMapping
    public Page<PostMainDto> getAllPosts(Pageable pageable){
        return postService.getAllPosts(pageable);
    }

    @GetMapping("/{id}")
    public PostDetailDto getPostById(@PathVariable Long id){
        return postService.getPostById(id);
    }
    //@valid + BlindingResult 로 검증 필요
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public PostResponseDto createPost(
            @RequestPart("post") PostRequestDto dto,
            @RequestPart(value = "images", required = false) List<MultipartFile> images
    ) {
        // 이미지 DTO에 추가
        dto.setImages(images);
        // 게시글 생성
        Post post = postService.createPost(dto);
        // 성공 메시지 반환
        return postMapper.postTOPostResponseDto(post);
    }

    @PutMapping("/{id}")
    public PostResponseDto updatePost(
            @PathVariable Long id,
            @RequestPart("post") PostRequestDto dto,
            @RequestParam("userId") Long userId,    //이부분 시큐리티 적용해야할듯?
            @RequestPart(value = "images", required = false) List<MultipartFile> images) {

        dto.setImages(images);
        Post post = postService.updatePost(id, dto ,userId);
        return postMapper.postTOPostResponseDto(post);
    }

    @DeleteMapping("/{id}") //if 문으로 equals로 어드민인지 유저인지 이런거 체크해서
    public void deletePost (@PathVariable Long id, @RequestParam("userId") Long userId) {
        postService.deletePost(id, userId);
    }
}
