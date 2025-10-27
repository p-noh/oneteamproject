package com.example.oneteamproject.domain.post.service;

import com.example.oneteamproject.domain.post.dto.PostDetailDto;
import com.example.oneteamproject.domain.post.dto.PostMainDto;
import com.example.oneteamproject.domain.post.dto.PostRequestDto;
import com.example.oneteamproject.domain.post.dto.PostResponseDto;
import com.example.oneteamproject.domain.post.entity.Post;
import com.example.oneteamproject.domain.post.entity.PostImage;
import com.example.oneteamproject.domain.post.mapper.PostMapper;
import com.example.oneteamproject.domain.post.repository.PostRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


//중복체크 유효성검사 해야하는지 체크하자
@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final FileStorageService fileStorageService;
    //매퍼도 포함 시켜야함
    private final PostMapper postMapper;

    //기본 전체 게시글
    public List<PostMainDto> getAllPosts(Pageable pageable){
        return postRepository.findAll()  //리스트 형식이면 Stream + map 사용해서 변환해주고 리스트로 모으는 과정이 필요하다 밑에 단건은
                .stream()
                .map(postMapper :: postToPostMainDto)
                .collect(Collectors.toList());
    }
    //단일 게시글 (기본)
    public PostDetailDto getPostById(Long id) {
        Post post = postRepository.findById(id)  //단건은 Post가 하나이므로 Mapper에 바로 전달 가능
                .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다."));
        return postMapper.postToPostDetailDto(post);
    }

    //최신순 게시글
    public List<PostMainDto> getPostsByLatest() {
        return postRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(postMapper::postToPostMainDto)
                .collect(Collectors.toList());
    }

    //별점순 게시글
    public List<PostMainDto> getPostsByRating() {
        return postRepository.findAllByOrderByRatingDesc()
                .stream()
                .map(postMapper::postToPostMainDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public PostResponseDto createPost(PostRequestDto dto) {
        Post post = postMapper.postRequestToPost(dto);

            if(dto.getImages() !=null) {      //첨부파일
               dto.getImages().forEach(file ->{
                   String filePath = fileStorageService.storeFile(file);

                   PostImage image =new PostImage();
                   image.setFilePath(filePath);
                   post.addImage(image);
               });
            }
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

        //이미지 업데이트 처리
        if (dto.getImages() != null) {
            post.getImages().clear();         // 기존 이미지 삭제
            dto.getImages().forEach(file -> {
                String filePath = fileStorageService.storeFile(file);

                PostImage image = new PostImage();
                image.setFilePath(filePath);
                post.addImage(image);
            });
        }


        Post updatedPost =postRepository.save(post);
        return postMapper.postTOPostResponseDto(updatedPost);
    }

    @Transactional
    public void deletePost(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다."));
        // post.deleteCascade();
        post.delete();
        postRepository.save(post);
    }
}
