package com.example.oneteamproject.domain.post.mapper;


import com.example.oneteamproject.domain.comment.mapper.CommentMapper;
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
import org.springframework.web.bind.annotation.PostMapping; // 이 import는 사용되지 않으므로 제거해도 좋습니다.


import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface PostMapper {

    //@Mapping(source = "createdAt", target = "createdAt")
    //@Mapping(source = "user.nickName", target = "nickName")
    PostMainDto postToPostMainDto(Post post);

    //@Mapping(target = "nickName", source = "user.nickName")
    //@Mapping(target = "skinType", source = "user.skinType")
    //@Mapping(target = "images", expression = "java(mapImages(post.getImages()))")
    // ▼▼▼▼▼ 여기를 수정했습니다 ▼▼▼▼▼
    //@Mapping(target = "comments", ignore = true) // 'source = "comments"' -> 'ignore = true'
    // ▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲▲
    PostDetailDto postToPostDetailDto(Post post);


    //@Mapping(source = "user.nickName", target = "nickName")
    //@Mapping(source = "board.id", target = "boardId")
    //@Mapping(target = "images", expression = "java(mapImages(post.getImages()))")
    PostResponseDto postTOPostResponseDto(Post post);


    //@Mapping(target = "id", ignore = true)
    //@Mapping(target = "user", ignore = true)
    //@Mapping(target = "board", ignore = true)
    //@Mapping(target = "comments", ignore = true)
    //@Mapping(target = "images", ignore = true)
    Post postRequestToPost(PostRequestDto dto);



    /*
    handleImages 메서드
        PostRequestDto → Post 변환 시, 자동 매핑이 안 되는 부분을 직접 처리 (dto 에 <String> 을 Entity의 <PostImage>로 변환하는부분)
        제네릭 구조 안에 있는 객체 타입이 엔티티랑 DTO에서 달라서 MapStruct가 자동 매핑을 못 한다 → 그래서 수동 매핑
    */

    // PostRequestDto.images → Post.images
    //@AfterMapping //단순한 매핑들은 위에서 자동매핑되고 images는 타입이 다른까 매핑끝나고 따로 여기서 다뤄라 어노테이션
    //default void handleImages(PostRequestDto dto, @MappingTarget Post post) {
    //    if (dto.getImages() != null) {
    //        // Service 단에서 File을 업로드하고 DTO의 images 필드를 List<String> (파일 경로)로 변환한 뒤
    //        // 이 메서드를 호출해야 합니다. 현재 DTO의 images는 List<MultipartFile>으로 보입니다.
    //        // 아래 로직은 List<MultipartFile> 기준입니다.
    //        dto.getImages().forEach(file -> {
    //            if (file != null && !file.isEmpty()) {
    //                PostImage image = new PostImage();
    //                // 주의: 여기서는 실제 파일 저장 경로가 아닌 원본 파일명을 사용하고 있습니다.
    //                // 실제로는 S3/로컬에 저장 후 반환된 경로를 사용해야 합니다.
    //                image.setFilePath(file.getOriginalFilename());
    //                post.addImage(image);
    //            }
    //        });
    //    }
    //}
    // Post.images → PostResponseDto.images
    //default List<String> mapImages(List<PostImage> images) {
    //    if (images == null) return new ArrayList<>();
    //    return images.stream()
    //            .map(PostImage::getFilePath)
    //            .collect(Collectors.toList());
    //}
}