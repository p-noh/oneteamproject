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
        //Page<Comment> commentPage = commentRepository.findByPostIdOrderByCreatedAtDesc(postId, pageable);
        Page<Comment> commentPage = commentRepository.findByPostIdAndDeletedAtIsNullOrderByPostId(postId, pageable);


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
    public CommentResponseDto createComment(CommentRequestDto dto, User u){  // 시큐리티로 작성자 체크를 해라?
        Comment comment = commentMapper.toEntity(dto);

        Post post = postRepository.findById(dto.getPostId())
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "게시글을 찾을 수 없습니다."));
        comment.addPost(post);
        //comment.setPost(post);
        //post.getComments().add(comment);

        User user = userRepository.findById(u.getId())
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "작성자를 찾을 수 없습니다."));
        comment.addUser(user);
        //comment.setUser(u);

        Comment saveComment = commentRepository.save(comment);

        // more business


        return commentMapper.toResponseDto(saveComment);
    }
    //수정
    @Transactional
    public CommentResponseDto updateComment(Long id, CommentRequestDto dto){  //작성자 권한 체크 다른사람 이 수정할수없게 다른부분도 체크하기 하나하나 적지말고 공통 로직으로 만들자 어드민파트도
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "댓글을 찾을 수 없습니다."));

        comment.setCommentContent(dto.getCommentContent());
        Comment updated = commentRepository.save(comment);
        return commentMapper.toResponseDto(updated);
    }

    @Transactional
    public void deleteComment(Long id, Long userId) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("댓글을 찾을 수 없습니다."));

        if(!comment.getUser().getId().equals(userId)) {
            throw new RuntimeException("본인 게시글만 삭제 가능합니다.");
        }

        comment.delete();
        //Comment savedComment =commentRepository.save(comment);
        //log.debug("@@@@@@{}@@@@@@@@@@@", savedComment.getDeletedAt());
    }
}