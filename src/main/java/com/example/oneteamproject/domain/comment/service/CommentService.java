package com.example.oneteamproject.domain.comment.service;

import com.example.oneteamproject.domain.comment.dto.CommentRequestDto;
import com.example.oneteamproject.domain.comment.dto.CommentResponseDto;
import com.example.oneteamproject.domain.comment.entity.Comment;
import com.example.oneteamproject.domain.comment.mapper.CommentMapper;
import com.example.oneteamproject.domain.comment.repository.CommentRepository;
import com.example.oneteamproject.domain.post.entity.Post;
import com.example.oneteamproject.domain.post.repository.PostRepository;
import com.example.oneteamproject.domain.user.entity.User;
import com.example.oneteamproject.domain.user.repository.UserRepository;
import com.example.oneteamproject.global.exception.BusinessException;
import com.example.oneteamproject.global.exception.ErrorCode;
import org.springframework.transaction.annotation.Transactional;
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
    public Page<CommentResponseDto> getCommentsByPost(Long postId, Pageable pageable) {
        // ===================== 수정 포인트 =====================
        // BEFORE
        // Page<Comment> commentPage = commentRepository.findByPostIdOrderByCreatedAtDesc(postId, pageable);
        // Page<Comment> commentPage = commentRepository.findByPostIdAndDeletedAtIsNullOrderByPostId(postId, pageable);

        // AFTER: 삭제되지 않은 것만 + 최신순(생성일 DESC)
        Page<Comment> commentPage = commentRepository
                .findByPostIdAndDeletedAtIsNullOrderByCreatedAtDesc(postId, pageable);
        // ======================================================

        return commentPage.map(commentMapper::toDto);
    }

    //유저별 댓글조회 관리자용
    public Page<CommentResponseDto> getCommentsByUser(Long userId, Pageable pageable) {
        return commentRepository.findByUser_Id(userId, pageable)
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
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "댓글을 찾을 수 없습니다."));
        return commentMapper.toResponseDto(comment);
    }

    //등록
    @Transactional
    public CommentResponseDto createComment(CommentRequestDto dto, User u){
        Comment comment = commentMapper.toEntity(dto);

        Post post = postRepository.findById(dto.getPostId())
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "게시글을 찾을 수 없습니다."));
        comment.addPost(post);

        User user = userRepository.findById(u.getId())
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "작성자를 찾을 수 없습니다."));
        comment.addUser(user);

        Comment saveComment = commentRepository.save(comment);
        return commentMapper.toResponseDto(saveComment);
    }

    //수정
    @Transactional
    public CommentResponseDto updateComment(Long id, CommentRequestDto dto){
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "댓글을 찾을 수 없습니다."));
        comment.setCommentContent(dto.getCommentContent());
        Comment updated = commentRepository.save(comment);
        return commentMapper.toResponseDto(updated);
    }

    @Transactional
    public void deleteComment(Long id, Long userId) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "댓글을 찾을 수 없습니다."));
        comment.delete();
    }
}
