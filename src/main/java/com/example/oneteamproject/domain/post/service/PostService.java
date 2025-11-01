package com.example.oneteamproject.domain.post.service;

import com.example.oneteamproject.domain.board.entity.Board;
import com.example.oneteamproject.domain.comment.mapper.CommentMapper;
import com.example.oneteamproject.domain.comment.repository.CommentRepository;
import com.example.oneteamproject.domain.post.dto.PostDetailDto;
import com.example.oneteamproject.domain.post.dto.PostMainDto;
import com.example.oneteamproject.domain.post.dto.PostRequestDto;
import com.example.oneteamproject.domain.post.dto.PostSearchCondition;
import com.example.oneteamproject.domain.post.entity.Post;
import com.example.oneteamproject.domain.post.entity.PostImage;
import com.example.oneteamproject.domain.post.mapper.PostMapper;
import com.example.oneteamproject.domain.post.repository.PostBoardRepository;
import com.example.oneteamproject.domain.post.repository.PostRepository;
import com.example.oneteamproject.domain.post.repository.PostUserRepository;

import com.example.oneteamproject.domain.user.entity.User;
import com.example.oneteamproject.global.config.FileService;
import com.example.oneteamproject.global.exception.BusinessException;
import com.example.oneteamproject.global.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;


//중복체크 유효성검사 해야하는지 체크하자
@Slf4j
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
    private final FileService fileService;
    /*
    //최신순 전체 게시글
    @Transactional(readOnly = true)// 이거 안해줘서 오류 날수도 있음
    public Page<PostMainDto> getAllPosts(Pageable pageable) {
        return postRepository.findAllByOrderByCreatedAtDesc(pageable)//리스트 형식이면 Stream + map 사용해서 변환해주고 리스트로 모으는 과정이 필요하다 밑에 단건은
                .map(postMapper::postToPostMainDto);
    }

     */
    //단일 게시글 상세 보기(기본)
    public PostDetailDto getPostDetail(Long postId, /*Pageable pageable,*/ String currentUserNickName) {
        Post post = postRepository.findByIdAndDeletedAtIsNull(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "게시글을 찾을 수 없습니다."));
/*
        if(post.getDeletedAt() != null) {
            throw new IllegalArgumentException("삭제 된 글입니다.");
        }
*/

        /*
        Page<Comment> commentPage = commentRepository.findByPostIdOrderByCreatedAtDesc(postId, pageable);

        Page<CommentResponseDto> commentDtos = commentPage.map(comment ->
                commentMapper.toDto(comment, comment.getUser().getNickName().equals(currentUserNickName))
        );
        */

        // @Entity -> DTO 로 변환하는 작업.
        //PostDetailDto dto = new PostDetailDto(post.getId(), post.getUser().getNickName()  .... );
        // 윗줄에 있는 노가다 작업을 자동화 해주는 mapstruct를 사용(아랫줄)하여 @Entity -> DTO 로 변환
        PostDetailDto dto = postMapper.postToPostDetailDto(post);
        //dto.setComments(commentDtos);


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
    public Post createPost(PostRequestDto dto, List<MultipartFile> images, User user) { // images 활용하여 파일 저장하기
        // 게시판 조회 (선택 안 된 경우 전체 게시판으로)
        Board board = postBoardRepository.findById(dto.getBoardId())
                .orElseGet(() -> postBoardRepository.findByBoardName("전체")
                        .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "게시판이 없습니다.")));

        // DTO → Entity 변환
        Post post = postMapper.postRequestToPost(dto);
        post.setBoard(board);
        post.setUser(user); // 로그인한 사용자 연결
        // File save
        List<Map<String, String>> imgUrls = null;
        try {
            // [!!] FileService를 사용하여 POST 타입으로 파일 저장
            imgUrls = fileService.saveFiles(images, FileService.UploadTarget.POST);

        } catch (IOException e) {
            // FileService에서 BusinessException을 던지지만, 기존 로직을 유지
            throw new BusinessException(ErrorCode.FILE_OPERATION_FAILED, "이미지 저장 중 오류 발생");
        }


        //List<PostImage> postImages = new ArrayList<>();
        PostImage postImage = null;
        for(Map<String, String> imgUrl : imgUrls) {
            postImage = new PostImage();
            postImage.setFileName(imgUrl.get("fileName"));
            postImage.setFilePath(imgUrl.get("filePath"));
            post.addImage(postImage);
        }
        //코치님 이 작성해주신 부분 post.setImages(postImages);
        //if(!postImages.isEmpty()) {
        //    post.setImages(postImages);
        //}


        Post savedPost = postRepository.save(post);
        return savedPost;
    }

//    // TODO: 공통 클래스로 이동하기
//    public List<Map<String, String>> saveFiles(List<MultipartFile> files) throws IOException {
//        List<Map<String, String>> storedFilePaths = new ArrayList<>();
//        /*private final*/ Path rootLocation = Paths.get("C:/Users/정이권/Desktop/6기/uploads/postImage/");
//
//        if(files == null || files.isEmpty()){
//            return storedFilePaths;
//        }
//
//        //try{
//            if(!Files.exists(rootLocation)){
//                Files.createDirectories(rootLocation);
//            }
//
//            Map<String, String> t = null;
//            for(MultipartFile file : files) {
//                if(file.isEmpty()) continue;
//
//                // 고유한 파일명 생성																			   +"."+ extension
//				String extension = StringUtils.getFilenameExtension(file.getOriginalFilename()); // 확장자 이름을 가져온다 안보이던걸 보여준다
//                String filename = UUID.randomUUID().toString() +"."+ extension;// +"_"+ file.getOriginalFilename()
//                Path targetPath = rootLocation.resolve(filename);
//
//                // 파일 저장
//                Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
//
//                // 상대 경로 or 절대 경로 저장 (선택)
//                t = new HashMap<>();
//                t.put("fileName", file.getOriginalFilename()); // 파일명
//                t.put("filePath", "/uploads/postImage/"+ filename);      // 웹 접근용 경로
//                storedFilePaths.add(t);
//            }
//        //}catch (IOException e){
//        //    throw  new RuntimeException("파일 저장 중 오류 발생", e);
//        //}
//
//        return storedFilePaths;
//    }

    @Transactional
    public Post updatePost(Long id , PostRequestDto dto, List<MultipartFile> images, Long userId) {
        Post post = postRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "게시글을 찾을 수 없습니다."));

        if (!post.getUser().getId().equals(userId)) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED, "본인 게시글만 수정 가능합니다.");
        }
        post.setTitle(dto.getTitle());
        post.setContent(dto.getContent());
        //post.setProductName(dto.getProductName());
        //post.setProductBrand(dto.getProductBrand());
        post.setRating(dto.getRating());

        //post.update(dto.getTitle(), dto.getContent(), dto.getRating());//내가 추가

        if (images != null && !images.isEmpty()) {  //내가 추가
            try {
                // [!!] FileService를 사용하여 POST 타입으로 파일 저장
                List<Map<String, String>> imgUrls = fileService.saveFiles(images, FileService.UploadTarget.POST);

                // (참고: 현재 로직은 기존 이미지를 삭제하지 않고 새 이미지를 '추가'합니다.)
                // (기존 이미지 삭제 로직이 필요하다면 FileService.deleteFile()을 호출해야 합니다.)
                //post.clearImages(); // 기존 이미지 제거
                for (Map<String, String> imgUrl : imgUrls) {
                    PostImage postImage = new PostImage();
                    postImage.setFileName(imgUrl.get("fileName"));
                    postImage.setFilePath(imgUrl.get("filePath"));
                    post.addImage(postImage);
                }
            } catch (IOException e) {
                throw new BusinessException(ErrorCode.FILE_OPERATION_FAILED, "이미지 저장 중 오류 발생");
            }
        }

        //이미지 업데이트 처리
        //post.getImages().clear();
        //if (dto.getImages() != null) {
        //    dto.getImages().forEach(file -> {
        //        PostImage image = new PostImage();
        //        image.setFileName(file.getOriginalFilename());
        //        image.setFilePath(file.getOriginalFilename());
        //        post.addImage(image);
        //    });
        //}

        return postRepository.save(post);
    }

    @Transactional
    public void deletePost(Long postId, Long userId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다."));

        // 작성자 확인
        if (!post.getUser().getId().equals(userId)) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED, "본인 게시글만 삭제 가능합니다.");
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
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "게시글을 찾을 수 없습니다."));
        return postMapper.postToPostDetailDto(post);
    }
    /*
    // 기존 DTO 반환 메서드 예시
    @Transactional(readOnly = true)
    public Page<PostMainDto> getAllPosts(Pageable pageable) {
        return postRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(postMapper::postToPostMainDto);
    }
    */
    @Transactional(readOnly = true)
    public Page<PostMainDto> getAllPosts(PostSearchCondition condition, Pageable pageable) {
        return postRepository.searchPosts(condition, pageable);
    }
}
