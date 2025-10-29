package com.example.oneteamproject.domain.post.service;

import com.example.oneteamproject.domain.board.entity.Board;
import com.example.oneteamproject.domain.post.dto.PostDetailDto;
import com.example.oneteamproject.domain.post.dto.PostMainDto;
import com.example.oneteamproject.domain.post.dto.PostRequestDto;
import com.example.oneteamproject.domain.post.entity.Post;
import com.example.oneteamproject.domain.post.entity.PostImage;
import com.example.oneteamproject.domain.post.mapper.PostMapper;
import com.example.oneteamproject.domain.post.repository.PostBoardRepository;
import com.example.oneteamproject.domain.post.repository.PostRepository;
import com.example.oneteamproject.domain.post.repository.PostUserRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


//중복체크 유효성검사 해야하는지 체크하자
@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    //매퍼도 포함 시켜야함                                                               //hasrole 서비스에서 하고 포스트코어서비스만들어서 관리자쪽이랑 연결하자
    private final PostMapper postMapper;
    private final PostBoardRepository postBoardRepository;
    private final PostUserRepository postuserRepository;
    /*
    //최신순 전체 게시글
    @Transactional(readOnly = true)// 이거 안해줘서 오류 날수도 있음
    public Page<PostMainDto> getAllPosts(Pageable pageable) {
        return postRepository.findAllByOrderByCreatedAtDesc(pageable)//리스트 형식이면 Stream + map 사용해서 변환해주고 리스트로 모으는 과정이 필요하다 밑에 단건은
                .map(postMapper::postToPostMainDto);
    }

     */
    //단일 게시글 (기본)
    public PostDetailDto getPostById(Long id) {
        Post post = postRepository.findById(id)  //단건은 Post가 하나이므로 Mapper에 바로 전달 가능
                .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다."));
        return postMapper.postToPostDetailDto(post);
    }
    //별점순 게시글
    public Page<PostMainDto> getPostsByRating(Pageable pageable) {
        return postRepository.findAllByOrderByRatingDesc(pageable)
                .map(postMapper::postToPostMainDto);
    }
    //게시판별 게시글 조회
    public Page<PostMainDto> getPostsByBoard(Long boardId, Pageable pageable) {
        return postRepository.findByBoardId(boardId, pageable)
                .map(postMapper::postToPostMainDto);
    }
    //유저별 게시글 조회
    public Page<PostMainDto> getPostsByUserNickname(String nickName, Pageable pageable) {
        return postRepository.findByUser_NickName(nickName, pageable)
                .map(postMapper::postToPostMainDto);
    }

    @Transactional(readOnly = true)
    public Post createPost(PostRequestDto dto) {
        Board board = postBoardRepository.findById(dto.getBoardId())
                .orElseThrow(() -> new IllegalArgumentException("게시판이 없습니다."));

        Post post = postMapper.postRequestToPost(dto);
        post.setBoard(board);

        return postRepository.save(post);
    }

    @Transactional(readOnly = true)
    public Post updatePost(Long id ,PostRequestDto dto, Long userId) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다."));

        if (!post.getUser().getId().equals(userId)) {
            throw new RuntimeException("본인 게시글만 수정 가능합니다.");
        }

        post.setTitle(dto.getTitle());
        post.setContent(dto.getContent());
        post.setProductName(dto.getProductName());
        post.setProductBrand(dto.getProductBrand());
        post.setRating(dto.getRating());

        //이미지 업데이트 처리
        post.getImages().clear();
        if (dto.getImages() != null) {
            dto.getImages().forEach(file -> {
                PostImage image = new PostImage();
                image.setFileName(file.getOriginalFilename());
                image.setFilePath(file.getOriginalFilename());
                post.addImage(image);
            });
        }
        return postRepository.save(post);
    }

    @Transactional(readOnly = true)
    public void deletePost(Long postId, Long userId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다."));

        // 작성자 확인
        if (!post.getUser().getId().equals(userId)) {
            throw new RuntimeException("본인 게시글만 삭제 가능합니다.");
        }
        // 논리 삭제
        post.delete();
    }
    @Transactional(readOnly = true)
    public Page<PostMainDto> getPostsFiltered(Long boardId,
                                              String searchType,
                                              String keyword,
                                              Pageable pageable) {
        Page<Post> postPage;

        if (boardId != null) {
            postPage = postRepository.findByBoardId(boardId, pageable);
        } else if ("nickName".equals(searchType) && keyword != null && !keyword.isEmpty()) {
            postPage = postRepository.findByUser_NickName(keyword, pageable);
        } else if ("rating".equals(searchType)) {
            postPage = postRepository.findAllByOrderByRatingDesc(pageable);
        } else {
            postPage = postRepository.findAllByOrderByCreatedAtDesc(pageable); // 최신순 기본
        }

        // Post → PostMainDto 변환
        return postPage.map(postMapper::postToPostMainDto);
    }

    // 기존 DTO 반환 메서드 예시
    @Transactional(readOnly = true)
    public Page<PostMainDto> getAllPosts(Pageable pageable) {
        return postRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(postMapper::postToPostMainDto);
    }
}
