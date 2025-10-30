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
import org.springframework.data.domain.PageRequest;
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

    /* =========================================
     *  내 프로필
     *  템플릿 경로: templates/userPage/my-profile.html
     * ========================================= */
    @GetMapping("/me")
    public String getMyProfile(@AuthenticationPrincipal CustomUserDetails userDetails,
                               Model model) {
        if (userDetails == null) return "redirect:/auth/login";
        UserProfileResponse profile = userService.getMyProfile(userDetails);
        model.addAttribute("profile", profile);
        model.addAttribute("activeTab", "profile");
        return "userPage/my-profile";
    }

    /* =========================================
     *  내가 쓴 글
     *  템플릿 경로: templates/userPage/my-posts.html
     * ========================================= */
    @GetMapping("/my-posts")
    public String getMyPosts(@AuthenticationPrincipal CustomUserDetails userDetails,
                             @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
                             @RequestParam(required = false) String searchType,
                             @RequestParam(required = false) String keyword,
                             @RequestParam(required = false) Integer rating,
                             @RequestParam(required = false, defaultValue = "createdAt") String sort,
                             Model model) {
        if (userDetails == null) return "redirect:/auth/login";

        Pageable effective = pageable;
        if ("rating".equalsIgnoreCase(sort)) {
            effective = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                    Sort.by(Sort.Direction.DESC, "rating"));
        } else {
            effective = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                    Sort.by(Sort.Direction.DESC, "createdAt"));
        }

        Page<UserPostListDto> postPage =
                userService.getMyPosts(userDetails, effective, searchType, keyword, rating);

        model.addAttribute("postPage", postPage);
        model.addAttribute("searchType", searchType);
        model.addAttribute("keyword", keyword);
        model.addAttribute("rating", rating);
        model.addAttribute("sort", sort);
        model.addAttribute("activeTab", "posts");
        return "userPage/my-posts";
    }

    /* =========================================
     *  내가 쓴 댓글
     *  템플릿 경로: templates/userPage/my-comments.html
     * ========================================= */
    @GetMapping("/my-comments")
    public String getMyComments(@AuthenticationPrincipal CustomUserDetails userDetails,
                                @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
                                Model model) {
        if (userDetails == null) return "redirect:/auth/login";

        Page<UserCommentListDto> commentPage = userService.getMyComments(userDetails, pageable);
        model.addAttribute("commentPage", commentPage);
        model.addAttribute("activeTab", "comments");
        return "userPage/my-comments";
    }

    /* =========================================
     *  프로필 수정 폼
     *  템플릿 경로: templates/userPage/update-profile-form.html
     * ========================================= */
    @GetMapping("/update-profile")
    public String showUpdateProfileForm(@AuthenticationPrincipal CustomUserDetails userDetails,
                                        Model model) {
        if (userDetails == null) return "redirect:/auth/login";

        UserProfileResponse profile = userService.getMyProfile(userDetails);
        model.addAttribute("email", profile.getEmail());
        model.addAttribute("userName", profile.getUserName());
        model.addAttribute("birthDate", profile.getBirthDate());

        if (!model.containsAttribute("updateRequest")) {
            UserProfileUpdateRequest updateRequest = new UserProfileUpdateRequest();
            updateRequest.setNickName(profile.getNickName());
            updateRequest.setProfileImage(profile.getProfileImage());
            updateRequest.setSkinType(profile.getSkinType()); // null 허용
            updateRequest.setGender(profile.getGender());     // null 허용
            model.addAttribute("updateRequest", updateRequest);
        }

        model.addAttribute("activeTab", "profile");
        return "userPage/update-profile-form";
    }

    /* =========================================
     *  프로필 수정 처리
     *  - 바인딩 오류만 로컬에서 처리(폼 복원)
     *  - 비즈니스 오류는 전역 핸들러(Alert)
     *  성공 메시지는 success 플래시 사용
     * ========================================= */
    @PostMapping("/update-profile")
    public String processUpdateProfile(@AuthenticationPrincipal CustomUserDetails userDetails,
                                       @Valid @ModelAttribute("updateRequest") UserProfileUpdateRequest request,
                                       BindingResult bindingResult,
                                       RedirectAttributes ra) {
        if (userDetails == null) return "redirect:/auth/login";

        if (bindingResult.hasErrors()) {
            ra.addFlashAttribute("org.springframework.validation.BindingResult.updateRequest", bindingResult);
            ra.addFlashAttribute("updateRequest", request);
            return "redirect:/user/update-profile";
        }

        userService.updateUserProfile(userDetails, request);
        ra.addFlashAttribute("success", "프로필이 성공적으로 수정되었습니다.");
        return "redirect:/user/me";
    }

    /* =========================================
     *  비밀번호 변경 폼
     *  템플릿 경로: templates/userPage/change-password-form.html
     * ========================================= */
    @GetMapping("/change-password")
    public String showChangePasswordForm(@AuthenticationPrincipal CustomUserDetails userDetails,
                                         Model model) {
        if (userDetails == null) return "redirect:/auth/login";

        if (!model.containsAttribute("passwordRequest")) {
            model.addAttribute("passwordRequest", new UserPasswordUpdateRequest("", ""));
        }
        model.addAttribute("activeTab", "profile");
        return "userPage/change-password-form";
    }

    /* =========================================
     *  비밀번호 변경 처리
     *  - 바인딩 오류만 로컬에서 처리(폼 복원)
     *  - 비즈니스 오류는 전역 핸들러(Alert)
     * ========================================= */
    @PostMapping("/change-password")
    public String processChangePassword(@AuthenticationPrincipal CustomUserDetails userDetails,
                                        @Valid @ModelAttribute("passwordRequest") UserPasswordUpdateRequest request,
                                        BindingResult bindingResult,
                                        RedirectAttributes ra) {
        if (userDetails == null) return "redirect:/auth/login";

        if (bindingResult.hasErrors()) {
            ra.addFlashAttribute("org.springframework.validation.BindingResult.passwordRequest", bindingResult);
            ra.addFlashAttribute("passwordRequest", request);
            return "redirect:/user/change-password";
        }

        userService.updateMyPassword(userDetails.getUserId(), request);
        ra.addFlashAttribute("success", "비밀번호가 성공적으로 변경되었습니다.");
        return "redirect:/user/me";
    }

    /* =========================================
     *  계정 탈퇴
     *  템플릿 경로: templates/userPage/withdraw.html
     * ========================================= */
    @GetMapping("/withdraw")
    public String showWithdrawForm(@AuthenticationPrincipal CustomUserDetails userDetails,
                                   Model model) {
        if (userDetails == null) return "redirect:/auth/login";
        model.addAttribute("activeTab", "withdraw");
        return "userPage/withdraw";
    }

    @PostMapping("/withdraw")
    public String processWithdrawal(@AuthenticationPrincipal CustomUserDetails userDetails,
                                    @RequestParam String currentPassword,
                                    RedirectAttributes ra) {
        if (userDetails == null) {
            ra.addFlashAttribute("alert", "로그인이 필요한 기능입니다.");
            return "redirect:/auth/login";
        }
        userService.withdrawUser(userDetails, currentPassword);
        return "redirect:/logout?withdrawn=true";
    }
}
