package com.example.oneteamproject.domain.user.controller;

import com.example.oneteamproject.domain.comment.dto.UserCommentListDto;
import com.example.oneteamproject.domain.post.dto.UserPostListDto;
import com.example.oneteamproject.domain.user.dto.UserPasswordUpdateRequest;
import com.example.oneteamproject.domain.user.dto.UserProfileResponse;
import com.example.oneteamproject.domain.user.dto.UserProfileUpdateRequest;
import com.example.oneteamproject.domain.user.service.UserService;
import com.example.oneteamproject.global.security.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public String getMyProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model
    ) {
        UserProfileResponse profile = userService.getMyProfile(userDetails);
        model.addAttribute("profile", profile);
        model.addAttribute("activeTab", "profile");
        return "userPage/my-profile";
    }

    @GetMapping("/my-posts")
    public String getMyPosts(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String sort,
            Model model
    ) {
        Page<UserPostListDto> postPage = userService.getMyPosts(userDetails, pageable);
        model.addAttribute("postPage", postPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("sort", sort);
        model.addAttribute("activeTab", "posts");
        return "userPage/my-posts";
    }

    @GetMapping("/my-comments")
    public String getMyComments(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String sort,
            Model model
    ) {
        Page<UserCommentListDto> commentPage = userService.getMyComments(userDetails, pageable);
        model.addAttribute("commentPage", commentPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("sort", sort);
        model.addAttribute("activeTab", "comments");
        return "userPage/my-comments";
    }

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
        model.addAttribute("activeTab", "profile");
        return "userPage/update-profile-form";
    }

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
            return "redirect:/user/update-profile";
        }
        try {
            userService.updateUserProfile(userDetails, request);
            redirectAttributes.addFlashAttribute("successMessage", "프로필이 성공적으로 수정되었습니다.");
            return "redirect:/user/me";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("updateRequest", request);
            return "redirect:/user/update-profile";
        }
    }

    // ✅ 간단 버전 비밀번호 변경 폼
    @GetMapping("/change-password")
    public String showChangePasswordForm(Model model) {
        if (!model.containsAttribute("passwordRequest")) {
            model.addAttribute("passwordRequest", new UserPasswordUpdateRequest("", ""));
        }
        model.addAttribute("activeTab", "profile");
        return "userPage/change-password-form";
    }

    // ✅ 간단 버전 비밀번호 변경 처리 (confirm 제거)
    @PostMapping("/change-password")
    public String processChangePassword(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @ModelAttribute("passwordRequest") UserPasswordUpdateRequest request,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.passwordRequest", bindingResult);
            redirectAttributes.addFlashAttribute("passwordRequest", request);
            return "redirect:/user/change-password";
        }

        try {
            userService.updateMyPassword(userDetails.getUserId(), request);
            redirectAttributes.addFlashAttribute("successMessage", "비밀번호가 성공적으로 변경되었습니다.");
            return "redirect:/user/me";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("passwordRequest", request);
            return "redirect:/user/change-password";
        }
    }

    @GetMapping("/withdraw")
    public String showWithdrawForm(Model model) {
        model.addAttribute("activeTab", "withdraw");
        return "userPage/withdraw";
    }

    @PostMapping("/withdraw")
    public String processWithdrawal(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam String currentPassword,
            RedirectAttributes redirectAttributes
    ) {
        try {
            userService.withdrawUser(userDetails, currentPassword);
            return "redirect:/logout?withdrawn=true";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "회원 탈퇴 실패: " + e.getMessage());
            return "redirect:/user/me";
        }
    }
}
