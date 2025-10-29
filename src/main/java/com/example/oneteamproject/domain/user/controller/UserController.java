package com.example.oneteamproject.domain.user.controller;

import com.example.oneteamproject.domain.comment.dto.UserCommentListDto;
import com.example.oneteamproject.domain.post.dto.UserPostListDto;
import com.example.oneteamproject.domain.user.dto.PasswordChangeRequest;
import com.example.oneteamproject.domain.user.dto.UserProfileResponse;
import com.example.oneteamproject.domain.user.dto.UserProfileUpdateRequest;
import com.example.oneteamproject.domain.user.service.UserService;
import com.example.oneteamproject.global.security.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/user") // [BASE PATH]
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // [1] 마이페이지 메인 - 프로필 조회
    @GetMapping("/me")
    public String getMyProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model
    ) {
        UserProfileResponse profile = userService.getMyProfile(userDetails);
        model.addAttribute("profile", profile);
        return "userPage/my-profile"; // [VIEW] templates/userPage/my-profile.html
    }

    // [2] 내가 쓴 게시글
    @GetMapping("/my-posts")
    public String getMyPosts(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable, // [수정] 오타 수정: sort="createdAt"
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String sort,
            Model model
    ) {
        Page<UserPostListDto> postPage = userService.getMyPosts(userDetails, pageable);
        model.addAttribute("postPage", postPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("sort", sort);
        return "userPage/my-posts"; // [VIEW]
    }

    // [3] 내가 쓴 댓글
    @GetMapping("/my-comments")
    public String getMyComments(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable, // [수정] 오타 수정: sort="createdAt"
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String sort,
            Model model
    ) {
        Page<UserCommentListDto> commentPage = userService.getMyComments(userDetails, pageable);
        model.addAttribute("commentPage", commentPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("sort", sort);
        return "userPage/my-comments"; // [VIEW]
    }

    // [4] 프로필 수정 폼
    @GetMapping("/update-profile")
    public String showUpdateProfileForm(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model
    ) {
        if (!model.containsAttribute("updateRequest")) {
            UserProfileResponse profile = userService.getMyProfile(userDetails);
            UserProfileUpdateRequest updateRequest = new UserProfileUpdateRequest();
            updateRequest.setNickName(profile.getNickName());
            updateRequest.setProfileImage(profile.getProfileImage());
            updateRequest.setSkinType(profile.getSkinType());
            updateRequest.setGender(profile.getGender());
            model.addAttribute("updateRequest", updateRequest);
        }
        return "userPage/update-profile-form"; // [VIEW]
    }

    // [5] 프로필 수정 처리
    @PostMapping("/update-profile")
    public String processUpdateProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @ModelAttribute("updateRequest") UserProfileUpdateRequest request,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.updateRequest", bindingResult);
            redirectAttributes.addFlashAttribute("updateRequest", request);
            return "redirect:/user/update-profile"; // [FIXED PATH]
        }
        try {
            userService.updateUserProfile(userDetails, request);
            redirectAttributes.addFlashAttribute("successMessage", "프로필이 성공적으로 수정되었습니다.");
            return "redirect:/user/me"; // [FIXED PATH]
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("updateRequest", request);
            return "redirect:/user/update-profile"; // [FIXED PATH]
        }
    }

    // [6] 비밀번호 변경 폼
    @GetMapping("/change-password")
    public String showChangePasswordForm(Model model) {
        if (!model.containsAttribute("passwordRequest")) {
            model.addAttribute("passwordRequest", new PasswordChangeRequest());
        }
        return "userPage/change-password-form"; // [VIEW]
    }

    // [7] 비밀번호 변경 처리
    @PostMapping("/change-password")
    public String processChangePassword(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @ModelAttribute("passwordRequest") PasswordChangeRequest request,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.passwordRequest", bindingResult);
            redirectAttributes.addFlashAttribute("passwordRequest", request);
            return "redirect:/user/change-password"; // [FIXED PATH]
        }
        try {
            userService.changePassword(userDetails, request);
            redirectAttributes.addFlashAttribute("successMessage", "비밀번호가 성공적으로 변경되었습니다.");
            return "redirect:/user/me"; // [FIXED PATH]
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("passwordRequest", request);
            return "redirect:/user/change-password"; // [FIXED PATH]
        }
    }

    // [8] 회원 탈퇴 폼
    @GetMapping("/withdraw")
    public String showWithdrawForm() {
        return "userPage/withdraw"; // [VIEW]
    }

    // [9] 회원 탈퇴 처리
    @PostMapping("/withdraw")
    public String processWithdrawal(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam String currentPassword,
            RedirectAttributes redirectAttributes
    ) {
        try {
            userService.withdrawUser(userDetails, currentPassword);
            // 탈퇴 성공 시 /logout 경로로 리다이렉트 (SecurityConfig가 처리 후 /login으로 보냄)
            return "redirect:/logout?withdrawn=true"; // [수정] 성공 후 로그아웃 URL
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "회원 탈퇴 실패: " + e.getMessage());
            return "redirect:/user/me"; // [FIXED PATH] 에러 시 마이페이지 메인으로
        }
    }
}