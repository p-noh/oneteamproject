package com.example.oneteamproject.domain.post.service;

import com.example.oneteamproject.domain.board.entity.Board;
import com.example.oneteamproject.domain.comment.dto.CommentResponseDto;
import com.example.oneteamproject.domain.comment.entity.Comment;
import com.example.oneteamproject.domain.comment.mapper.CommentMapper;
import com.example.oneteamproject.domain.comment.repository.CommentRepository;
import com.example.oneteamproject.domain.post.dto.PostDetailDto;
import com.example.oneteamproject.domain.post.dto.PostMainDto;
import com.example.oneteamproject.domain.post.dto.PostRequestDto;
import com.example.oneteamproject.domain.post.entity.Post;
import com.example.oneteamproject.domain.post.entity.PostImage;
import com.example.oneteamproject.domain.post.mapper.PostMapper;
import com.example.oneteamproject.domain.post.repository.PostBoardRepository;
import com.example.oneteamproject.domain.post.repository.PostRepository;
import com.example.oneteamproject.domain.post.repository.PostUserRepository;

import com.example.oneteamproject.domain.user.entity.User;
import com.example.oneteamproject.domain.user.repository.UserRepository;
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
    private final CommentMapper commentMapper;
    private final CommentRepository commentRepository;
    /*
    //최신순 전체 게시글
    @Transactional(readOnly = true)// 이거 안해줘서 오류 날수도 있음
    public Page<PostMainDto> getAllPosts(Pageable pageable) {
        return postRepository.findAllByOrderByCreatedAtDesc(pageable)//리스트 형식이면 Stream + map 사용해서 변환해주고 리스트로 모으는 과정이 필요하다 밑에 단건은
                .map(postMapper::postToPostMainDto);
    }

     */
    //단일 게시글 상세 보기(기본)
    public PostDetailDto getPostDetail(Long postId, Pageable pageable, String currentUserNickName) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("게시글을 찾을 수 없습니다."));

        Page<Comment> commentPage = commentRepository.findByPostIdOrderByCreatedAtDesc(postId, pageable);

        Page<CommentResponseDto> commentDtos = commentPage.map(comment ->
                commentMapper.toDto(comment, comment.getUser().getNickName().equals(currentUserNickName))
        );

        PostDetailDto dto = postMapper.postToPostDetailDto(post);
        dto.setComments(commentDtos);
        return dto;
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

    @Transactional
    public Post createPost(PostRequestDto dto, User user) {
        // 게시판 조회 (선택 안 된 경우 전체 게시판으로)
        Board board = postBoardRepository.findById(dto.getBoardId())
                .orElseGet(() -> postBoardRepository.findByBoardName("전체")
                        .orElseThrow(() -> new IllegalArgumentException("게시판이 없습니다.")));

        // DTO → Entity 변환
        Post post = postMapper.postRequestToPost(dto);
        post.setBoard(board);

        // 로그인한 사용자 연결
        post.setUser(user);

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
    @Transactional(readOnly = true)
    public PostDetailDto getPostForEdit(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("게시글을 찾을 수 없습니다."));
        return postMapper.postToPostDetailDto(post);
    }
    // 기존 DTO 반환 메서드 예시
    @Transactional(readOnly = true)
    public Page<PostMainDto> getAllPosts(Pageable pageable) {
        return postRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(postMapper::postToPostMainDto);
    }
}
