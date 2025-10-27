package com.example.oneteamproject.domain.comment.mapper;


import com.example.oneteamproject.domain.comment.dto.CommentRequestDto;
import com.example.oneteamproject.domain.comment.dto.CommentResponseDto;
import com.example.oneteamproject.domain.comment.entity.Comment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CommentMapper {

    @Mapping(source = "user.nickName", target = "nickName")
    @Mapping(source = "post.id", target = "postId")
    CommentResponseDto toResponseDto(Comment comment);


    Comment toEntity(CommentRequestDto dto);
}
