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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /* =========================================
     *  내 프로필
     * ========================================= */
    @GetMapping("/me")
    public String getMyProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model
    ) {
        if (userDetails == null) return "redirect:/auth/login";
        UserProfileResponse profile = userService.getMyProfile(userDetails);
        model.addAttribute("profile", profile);
        model.addAttribute("activeTab", "profile");
        return "userPage/my-profile";
    }


    @GetMapping("/my-posts")
    public String getMyPosts(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @RequestParam(required = false) String searchType,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer rating,
            @RequestParam(required = false, defaultValue = "createdAt") String sort,
            Model model
    ) {
        if (userDetails == null) return "redirect:/auth/login";

        // 정렬 파라미터에 따라 Pageable 재구성
        Pageable effective = pageable;
        if ("rating".equalsIgnoreCase(sort)) {
            effective = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                    Sort.by(Sort.Direction.DESC, "rating"));
        } else {
            // 기본값: 최신순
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
     *  내가 쓴 댓글 목록
     * ========================================= */
    @GetMapping("/my-comments")
    public String getMyComments(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            Model model
    ) {
        if (userDetails == null) return "redirect:/auth/login";

        Page<UserCommentListDto> commentPage = userService.getMyComments(userDetails, pageable);
        model.addAttribute("commentPage", commentPage);
        model.addAttribute("activeTab", "comments");
        return "userPage/my-comments";
    }

    /* =========================================
     *  프로필 수정 폼
     * ========================================= */
    @GetMapping("/update-profile")
    public String showUpdateProfileForm(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model
    ) {
        if (userDetails == null) return "redirect:/auth/login";

        // 항상 프로필 조회해서 '읽기 전용' 값은 무조건 채워준다 (검증 에러로 돌아올 때도 필요)
        UserProfileResponse profile = userService.getMyProfile(userDetails);
        model.addAttribute("email", profile.getEmail());
        model.addAttribute("userName", profile.getUserName());
        model.addAttribute("birthDate", profile.getBirthDate());

        // updateRequest만 없으면 새로 채워준다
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
     * ========================================= */
    @PostMapping("/update-profile")
    public String processUpdateProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @ModelAttribute("updateRequest") UserProfileUpdateRequest request,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (userDetails == null) return "redirect:/auth/login";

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
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "처리 중 오류가 발생했습니다.");
            redirectAttributes.addFlashAttribute("updateRequest", request);
            return "redirect:/user/update-profile";
        }
    }

    /* =========================================
     *  비밀번호 변경 폼
     * ========================================= */
    @GetMapping("/change-password")
    public String showChangePasswordForm(Model model,
                                         @AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails == null) return "redirect:/auth/login";

        if (!model.containsAttribute("passwordRequest")) {
            model.addAttribute("passwordRequest", new UserPasswordUpdateRequest("", ""));
        }
        model.addAttribute("activeTab", "profile");
        return "userPage/change-password-form";
    }

    /* =========================================
     *  비밀번호 변경 처리
     * ========================================= */
    @PostMapping("/change-password")
    public String processChangePassword(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @ModelAttribute("passwordRequest") UserPasswordUpdateRequest request,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (userDetails == null) return "redirect:/auth/login";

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
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "처리 중 오류가 발생했습니다.");
            redirectAttributes.addFlashAttribute("passwordRequest", request);
            return "redirect:/user/change-password";
        }
    }

    /* =========================================
     *  계정 탈퇴 폼
     * ========================================= */
    @GetMapping("/withdraw")
    public String showWithdrawForm(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        if (userDetails == null) return "redirect:/auth/login";
        model.addAttribute("activeTab", "withdraw");
        return "userPage/withdraw";
    }


    @PostMapping("/withdraw")
    public String processWithdrawal(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam String currentPassword,
            RedirectAttributes redirectAttributes
    ) {
        if (userDetails == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "로그인이 필요한 기능입니다.");
            return "redirect:/auth/login";
        }
        try {
            userService.withdrawUser(userDetails, currentPassword);
            return "redirect:/logout?withdrawn=true";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "회원 탈퇴 실패: " + e.getMessage());
            return "redirect:/user/me";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "처리 중 오류가 발생했습니다.");
            return "redirect:/user/me";
        }
    }
}
