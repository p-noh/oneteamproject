package com.example.oneteamproject.domain.post.controller;

import com.example.oneteamproject.domain.post.dto.PostDetailDto;
import com.example.oneteamproject.domain.post.dto.PostMainDto;
import com.example.oneteamproject.domain.post.dto.PostRequestDto;
import com.example.oneteamproject.domain.post.dto.PostResponseDto;
import com.example.oneteamproject.domain.post.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/posts")
public class PostController {

    private final PostService postService;

    @GetMapping
    public List<PostMainDto> getAllPosts(Pageable pageable){
        return postService.getAllPosts(pageable);
    }

    @GetMapping("/{id}")
    public PostDetailDto getPostById(@PathVariable Long id){
        return postService.getPostById(id);
    }

    @PostMapping//첨부파일 관련 (consumes = MediaType.MULTIPART_FORM_DATA_VALUE)            //@valid + BlindingResult 로 검증 필요 ?
    public PostResponseDto createPost(@RequestPart("post") PostRequestDto dto,@RequestPart(value = "images", required = false) List<MultipartFile> images){

        dto.setImages(images);   //Dto에 이미지 파일 추가
        return postService.createPost(dto);
    }

    @PutMapping("/{id}")
    public PostResponseDto updatePost(@PathVariable Long id,@RequestPart("post") PostRequestDto dto, @RequestPart(value = "images", required = false) List<MultipartFile> images) {

        dto.setImages(images);
        return postService.updatePost(id, dto);
    }

    @DeleteMapping("/{id}") //if 문으로 equals로 어드민인지 유저인지 이런거 체크해서
    public void deletePost (@PathVariable Long id) {
        postService.deletePost(id);
    }
}
