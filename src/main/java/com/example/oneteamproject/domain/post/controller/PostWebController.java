package com.example.oneteamproject.domain.post.controller;

import com.example.oneteamproject.domain.post.dto.*;
import com.example.oneteamproject.domain.user.entity.User;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import com.example.oneteamproject.domain.board.service.UserBoardService;
import com.example.oneteamproject.domain.comment.dto.CommentRequestDto;
import com.example.oneteamproject.domain.comment.dto.CommentResponseDto;
import com.example.oneteamproject.domain.comment.service.CommentService;
import com.example.oneteamproject.domain.post.repository.PostBoardRepository;
import com.example.oneteamproject.domain.post.service.PostService;
import com.example.oneteamproject.global.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/posts")
public class PostWebController {
    private final PostService postService;
    private final PostBoardRepository postBoardRepository;
    private final UserBoardService boardService;
    private final CommentService commentService;

    //게시글 목록 페이지
    /*
    @GetMapping
    public String getAllPosts(Model model, Pageable pageable){
        Page<PostMainDto> posts = postService.getAllPosts(pageable);
        model.addAttribute("posts", posts);//매핑 : ${posts}"
        model.addAttribute("currentPage", posts.getNumber() + 1);  // 1-based page
        model.addAttribute("totalPages", posts.getTotalPages());
        return "posts/list";
    }
    */
    /*
    @GetMapping
    public String getAllPosts(Model model,
                              @RequestParam(required = false) Long boardId,
                              @RequestParam(required = false) String searchType,
                              @RequestParam(required = false) String keyword,
                              Pageable pageable,
                              @AuthenticationPrincipal CustomUserDetails customUserDetails) {

        Page<PostMainDto> posts = postService.getPostsFiltered(boardId, searchType, keyword, pageable);

        model.addAttribute("posts", posts);
        model.addAttribute("currentPage", posts.getNumber() + 1);
        model.addAttribute("totalPages", posts.getTotalPages());

        model.addAttribute("boards", postBoardRepository.findAll());
        model.addAttribute("selectedBoardId", boardId);
        model.addAttribute("searchType", searchType);
        model.addAttribute("keyword", keyword);

        model.addAttribute("loggedInUser", customUserDetails); // 로그인 여부 확인용

        return "posts/list";
    }
    */
    @GetMapping
    public String getAllPosts(@ModelAttribute PostSearchCondition condition,
                              Pageable pageable,
                              @AuthenticationPrincipal CustomUserDetails customUserDetails,
                              Model model){
        log.debug("### condition: {}", condition);
        log.debug("### pageable: {}", pageable);
        Page<PostMainDto> p = postService.getAllPosts(condition, pageable);
        log.debug("### Page<PostMainDto>: {}", p);
        if (customUserDetails != null) {
            model.addAttribute("loggedInUser", customUserDetails);
            log.debug("### Logged in user: {}", customUserDetails.getUsername());
        } else {
            log.debug("### No user logged in.");
        }
        model.addAttribute("condition", condition);
        model.addAttribute("posts", p);
        model.addAttribute("currentPage", p.getNumber() + 1); // getNumber()는 0부터 시작하므로 +1
        model.addAttribute("totalPages", p.getTotalPages());
        model.addAttribute("boards", boardService.getActiveBoards());
        return "posts/list";
    }



    //게시글 상세 페이지
    @GetMapping("/{id}")
    public String getPostDetail(
            @PathVariable Long id,
            @PageableDefault Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model
    ) {
        PostDetailDto post = postService.getPostDetail(id);
        Page<CommentResponseDto> comments = commentService.getCommentsByPost(id, pageable);

        model.addAttribute("post", post);
        model.addAttribute("comments", comments);
        model.addAttribute("newComment", new CommentRequestDto());

        return "posts/detail";
    }
    @GetMapping("/new")
    public String createPostForm(Model model) {
        model.addAttribute("postRequestDto", new PostRequestDto()); // <-- 꼭 추가
        model.addAttribute("boards", boardService.getActiveBoards()); // 게시판 리스트도 같이 추가
        return "posts/create";
    }
    // 게시글 작성
    //@valid + BlindingResult 로 검증 필요
    @PostMapping
    public String createPost(@Valid @ModelAttribute PostRequestDto dto,
                             BindingResult bindingResult,
                             @RequestParam(required = false) List<MultipartFile> images,
                             @AuthenticationPrincipal CustomUserDetails customUserDetails,
                             RedirectAttributes redirectAttributes) { //RedirectAttributes 메세지 한번 띄우기
        if (bindingResult.hasErrors()) {
            log.debug("### DTO 내용: {}", dto);
            log.debug("### Errors: {}", bindingResult.getAllErrors());
            redirectAttributes.addFlashAttribute("errorMessage", "입력값을 확인해주세요.");
            redirectAttributes.addFlashAttribute("postRequestDto", dto);
            return "redirect:/posts/new";
        }
        User loginUser = customUserDetails.getUser();
        // 2. 서비스 호출 시 User 객체 전달
        postService.createPost(dto, images, loginUser);
        redirectAttributes.addFlashAttribute("successMessage", "게시글이 등록되었습니다.");

        return "redirect:/posts";
    }
    // 게시글 수정 폼
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        PostDetailDto post = postService.getPostForEdit(id);
        model.addAttribute("post", post);
        return "posts/edit";
    }
    //게시글 수정
    @PostMapping("/{id}/edit")
    public String updatePost(@PathVariable Long id,
                             @ModelAttribute PostRequestDto dto,
                             @AuthenticationPrincipal CustomUserDetails customUserDetails,//서비스에서 작성자가 본인이 맞는지 확인때문에
                             @RequestParam(required = false) List<MultipartFile> images,
                             RedirectAttributes redirectAttributes) {
        Long userId = customUserDetails.getUserId();
        postService.updatePost(id, dto, images,userId);
        redirectAttributes.addFlashAttribute("successMessage", "게시글이 수정되었습니다.");
        return "redirect:/posts";
    }
    @PostMapping("/{id}/delete")
    public String deletePost(@PathVariable Long id,
                             @AuthenticationPrincipal CustomUserDetails customUserDetails,
                             RedirectAttributes redirectAttributes) {
        Long userId = customUserDetails.getUserId();
        postService.deletePost(id, userId);
        redirectAttributes.addFlashAttribute("successMessage", "게시글이 삭제되었습니다.");
        return "redirect:/posts";
    }
}