package com.example.oneteamproject.domain.post.service;

import com.example.oneteamproject.global.common.*;
import com.example.oneteamproject.domain.post.dto.PostRequestDto;
import com.example.oneteamproject.domain.post.dto.PostResponseDto;
import com.example.oneteamproject.domain.post.entity.Post;
import com.example.oneteamproject.domain.post.entity.PostImage;
import com.example.oneteamproject.domain.post.mapper.PostMapper;
import com.example.oneteamproject.domain.post.repository.PostImageRepository;
import com.example.oneteamproject.domain.post.repository.PostRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;


@Slf4j
@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final PostImageRepository postImageRepository;
    //매퍼도 포함 시켜야함
    private final PostMapper postMapper;


    public List<PostResponseDto> getAllPosts(){
        return postRepository.findAll()  //리스트 형식이면 Stream + map 사용해서 변환해주고 리스트로 모으는 과정이 필요하다 밑에 단건은
                .stream()
                .map(postMapper :: postTOPostResponseDto)
                .collect(Collectors.toList());
    }


    public PostResponseDto getPostById(Long id) {
        Post post = postRepository.findById(id)  //단건은 Post가 하나이므로 Mapper에 바로 전달 가능
               .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다."));
        return postMapper.postTOPostResponseDto(post);
    }

    @Transactional
    public PostResponseDto createPost(PostRequestDto dto) {
        Post post = postMapper.postRequestToPost(dto);
        Post savePost = postRepository.save(post);
        return postMapper.postTOPostResponseDto(savePost);
    }

    @Transactional
    public PostResponseDto updatePost(Long id ,PostRequestDto dto) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다."));

        post.setTitle(dto.getTitle());
        post.setContent(dto.getContent());
        post.setProductName(dto.getProductName());
        post.setProductBrand(dto.getProductBrand());
        post.setRating(dto.getRating());

        Post updatedPost =postRepository.save(post);
        return postMapper.postTOPostResponseDto(updatedPost);
    }

    @Transactional
    public void deletePost(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다."));
        post.delete();
        postRepository.save(post);
    }
}
