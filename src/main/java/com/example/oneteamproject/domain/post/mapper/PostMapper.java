package com.example.oneteamproject.domain.post.mapper;


import com.example.oneteamproject.domain.post.dto.PostDetailDto;
import com.example.oneteamproject.domain.post.dto.PostMainDto;
import com.example.oneteamproject.domain.post.dto.PostRequestDto;
import com.example.oneteamproject.domain.post.dto.PostResponseDto;
import com.example.oneteamproject.domain.post.entity.Post;
import com.example.oneteamproject.domain.post.entity.PostImage;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.springframework.web.bind.annotation.PostMapping;


import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface PostMapper {

    @Mapping(source = "createdAt", target = "createdAt")
    @Mapping(source = "user.nickName", target = "nickName")
    PostMainDto postToPostMainDto(Post post);

    @Mapping(target = "nickName", source = "user.nickName")
    @Mapping(target = "skinType", source = "user.skinType")
    @Mapping(target = "images", expression = "java(mapImages(post.getImages()))")
    @Mapping(target = "comments", source = "comments")
    PostDetailDto postToPostDetailDto(Post post);


    @Mapping(source = "user.nickName", target = "nickName")
    @Mapping(source = "board.id", target = "boardId")
    @Mapping(target = "images", expression = "java(mapImages(post.getImages()))")
    PostResponseDto postTOPostResponseDto(Post post);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "board", ignore = true)
    @Mapping(target = "comments", ignore = true)
    @Mapping(target = "images", ignore = true)
    Post postRequestToPost(PostRequestDto dto);



    /*
    handleImages 메서드
        PostRequestDto → Post 변환 시, 자동 매핑이 안 되는 부분을 직접 처리 (dto 에 <String> 을 Entity의 <PostImage>로 변환하는부분)
        제네릭 구조 안에 있는 객체 타입이 엔티티랑 DTO에서 달라서 MapStruct가 자동 매핑을 못 한다 → 그래서 수동 매핑
    */

    // PostRequestDto.images → Post.images
    @AfterMapping //단순한 매핑들은 위에서 자동매핑되고 images는 타입이 다른까 매핑끝나고 따로 여기서 다뤄라 어노테이션
    default void handleImages(PostRequestDto dto, @MappingTarget Post post) {
        if (dto.getImages() != null) {
            dto.getImages().forEach(file -> {
                PostImage image = new PostImage();
                image.setFilePath(file.getOriginalFilename());
                post.addImage(image);
            });
        }
    }
    // Post.images → PostResponseDto.images
    default List<String> mapImages(List<PostImage> images) {
        if (images == null) return new ArrayList<>();
        return images.stream()
                .map(PostImage::getFilePath)
                .collect(Collectors.toList());
    }
}



