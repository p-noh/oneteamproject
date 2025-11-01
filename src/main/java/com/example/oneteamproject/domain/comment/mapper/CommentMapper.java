package com.example.oneteamproject.domain.comment.mapper;


import com.example.oneteamproject.domain.comment.dto.CommentRequestDto;
import com.example.oneteamproject.domain.comment.dto.CommentResponseDto;
import com.example.oneteamproject.domain.comment.entity.Comment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CommentMapper {

    @Mapping(source = "user.nickName", target = "nickName")
    @Mapping(source = "post.id", target = "postId")
    CommentResponseDto toResponseDto(Comment comment);

    @Mapping(target = "post", ignore = true) // Service에서 주입
    @Mapping(target = "user", ignore = true) // Service에서 주입
    @Mapping(target = "id", ignore = true)
    Comment toEntity(CommentRequestDto dto);

    //@Mapping(target = "owner", expression = "java(isOwner)")
    @Mapping(source = "user.email", target = "email")
    CommentResponseDto toDto(Comment comment);

    //List<CommentResponseDto> toDtoList(List<Comment> comments);
}
