package com.example.oneteamproject.domain.comment.service;


import com.example.oneteamproject.domain.comment.dto.CommentRequestDTO;
import com.example.oneteamproject.domain.comment.dto.CommentResponseDto;
import com.example.oneteamproject.domain.comment.entity.Comment;
import com.example.oneteamproject.domain.comment.mapper.CommentMapper;
import com.example.oneteamproject.domain.comment.repository.CommentRepository;
import com.example.oneteamproject.domain.post.entity.Post;
import com.example.oneteamproject.domain.post.repository.PostRepository;
import com.example.oneteamproject.domain.user.entity.User;
import com.example.oneteamproject.domain.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final CommentMapper commentMapper;

    //게시글별 댓글조회랑 페이징 적용?
    public Page<CommentResponseDto> getCommentByPost(Long postId , Pageable pageable) {
        return commentRepository.findByPostId(postId, pageable)
                .map(commentMapper::toResponseDto);
    }
    //유저별 댓글조회 관리자용
    public Page<CommentResponseDto> getCommentByUser(Long userId, Pageable pageable) {
        return commentRepository.findByUserId(userId, pageable)
                .map(commentMapper::toResponseDto);
    }
    //전체 댓글 조회 관리자용
    public Page<CommentResponseDto> getAllComments(Pageable pageable) {
        return commentRepository.findAll(pageable)
                .map(commentMapper::toResponseDto);
    }

    //get 기본 단일조회
    public CommentResponseDto getCommentById(Long id){
        Comment comment =commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("댓글을 찾을 수 없습니다."));
        return commentMapper.toResponseDto(comment);
    }

    @Transactional
    public CommentResponseDto createComment(CommentRequestDTO dto){
        Post post = postRepository.findById(dto.getPostId())
                .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다."));
        User user = userRepository.findByNickName(dto.getNickName()) // nickName 기준 조회
                .orElseThrow(() -> new RuntimeException("작성자를 찾을 수 없습니다."));

        Comment comment = commentMapper.toEntity(dto);
        comment.setPost(post);
        comment.setUser(user);

        Comment saved = commentRepository.save(comment);
        return commentMapper.toResponseDto(saved);
    }

    @Transactional



}