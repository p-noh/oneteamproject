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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @ModelAttribute
    public void addLoggedInUserToModel(Model model, @AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails != null) {
            // (이 DTO에는 썸네일(profileThumbUrl) 필드가 포함되어 있어야 합니다)
            UserProfileResponse loggedInUser = userService.getMyProfile(userDetails);
            model.addAttribute("loggedInUser", loggedInUser);
        }
    }


    @GetMapping("/me")
    public String getMyProfile(@AuthenticationPrincipal CustomUserDetails userDetails,
                               Model model,
                               RedirectAttributes ra) {
        if (userDetails == null) {
            ra.addFlashAttribute("errorMessage", "로그인이 필요한 기능입니다.");
            return "redirect:/auth/login";
        }

        Object loggedInUser = model.getAttribute("loggedInUser");
        if (loggedInUser != null) {
            model.addAttribute("profile", loggedInUser);
        } else {
            UserProfileResponse profile = userService.getMyProfile(userDetails);
            model.addAttribute("profile", profile);
        }

        model.addAttribute("activeTab", "profile");
        return "userPage/my-profile";
    }


    @GetMapping("/my-posts")
    public String getMyPosts(@AuthenticationPrincipal CustomUserDetails userDetails,
                             @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
                             Pageable pageable,
                             @RequestParam(required = false) String searchType,
                             @RequestParam(required = false) String keyword,
                             @RequestParam(required = false) Integer rating,
                             @RequestParam(required = false, defaultValue = "createdAt") String sort,
                             Model model,
                             RedirectAttributes ra) {

        if (userDetails == null) {
            ra.addFlashAttribute("errorMessage", "로그인이 필요한 기능입니다.");
            return "redirect:/auth/login";
        }

        Sort sortSpec = "rating".equalsIgnoreCase(sort)
                ? Sort.by(Sort.Direction.DESC, "rating")
                : Sort.by(Sort.Direction.DESC, "createdAt");

        Pageable effective = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sortSpec);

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


    @GetMapping("/my-comments")
    public String getMyComments(@AuthenticationPrincipal CustomUserDetails userDetails,
                                Pageable pageable,
                                @RequestParam(required = false) String searchType,
                                @RequestParam(required = false) String keyword,
                                @RequestParam(required = false, defaultValue = "createdAt,desc") String sort, // 템플릿과 맞춤
                                Model model,
                                RedirectAttributes ra) {
        if (userDetails == null) {
            ra.addFlashAttribute("errorMessage", "로그인이 필요한 기능입니다.");
            return "redirect:/auth/login";
        }

        Sort sortSpec;
        if (sort != null && sort.contains(",")) {
            List<String> sortParams = Arrays.asList(sort.split(","));
            String property = sortParams.get(0);
            Sort.Direction direction = Sort.Direction.fromString(sortParams.get(1));
            sortSpec = Sort.by(direction, property);
        } else {
            sortSpec = Sort.by(Sort.Direction.DESC, "createdAt"); // 기본값
        }

        Pageable effectivePageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sortSpec);

        Page<UserCommentListDto> commentPage = userService.getMyComments(userDetails, effectivePageable, searchType, keyword);

        model.addAttribute("commentPage", commentPage);

        model.addAttribute("searchType", searchType);
        model.addAttribute("keyword", keyword);
        model.addAttribute("sort", sort);

        model.addAttribute("activeTab", "comments");
        return "userPage/my-comments";
    }


    @GetMapping("/update-profile")
    public String showUpdateProfileForm(@AuthenticationPrincipal CustomUserDetails userDetails,
                                        Model model,
                                        RedirectAttributes ra) {
        if (userDetails == null) {
            ra.addFlashAttribute("errorMessage", "로그인이 필요한 기능입니다.");
            return "redirect:/auth/login";
        }

        UserProfileResponse profile = (UserProfileResponse) model.getAttribute("loggedInUser");
        if (profile == null) {
            // 예외 상황 처리
            profile = userService.getMyProfile(userDetails);
        }

        model.addAttribute("profile", profile);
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


    @PostMapping("/update-profile")
    public String processUpdateProfile(@AuthenticationPrincipal CustomUserDetails userDetails,
                                       @Valid @ModelAttribute("updateRequest") UserProfileUpdateRequest request,
                                       BindingResult bindingResult,
                                       @RequestParam(value = "profileImageFile", required = false) MultipartFile profileImageFile,
                                       RedirectAttributes ra) {
        if (userDetails == null) {
            ra.addFlashAttribute("errorMessage", "로그인이 필요한 기능입니다.");
            return "redirect:/auth/login";
        }

        if (bindingResult.hasErrors()) {
            ra.addFlashAttribute("org.springframework.validation.BindingResult.updateRequest", bindingResult);
            ra.addFlashAttribute("updateRequest", request);
            return "redirect:/user/update-profile";
        }
        userService.updateUserProfile(userDetails, request, profileImageFile);
        ra.addFlashAttribute("successMessage", "프로필이 성공적으로 수정되었습니다."); // ✅ 키 통일
        return "redirect:/user/me";
    }


    @GetMapping("/change-password")
    public String showChangePasswordForm(@AuthenticationPrincipal CustomUserDetails userDetails,
                                         Model model,
                                         RedirectAttributes ra) {
        if (userDetails == null) {
            ra.addFlashAttribute("errorMessage", "로그인이 필요한 기능입니다.");
            return "redirect:/auth/login";
        }

        if (!model.containsAttribute("passwordRequest")) {
            model.addAttribute("passwordRequest", new UserPasswordUpdateRequest("", ""));
        }
        model.addAttribute("activeTab", "profile");
        return "userPage/change-password-form";
    }


    @PostMapping("/change-password")
    public String processChangePassword(@AuthenticationPrincipal CustomUserDetails userDetails,
                                        @Valid @ModelAttribute("passwordRequest") UserPasswordUpdateRequest request,
                                        BindingResult bindingResult,
                                        RedirectAttributes ra) {
        if (userDetails == null) {
            ra.addFlashAttribute("errorMessage", "로그인이 필요한 기능입니다.");
            return "redirect:/auth/login";
        }

        if (bindingResult.hasErrors()) {
            ra.addFlashAttribute("org.springframework.validation.BindingResult.passwordRequest", bindingResult);
            ra.addFlashAttribute("passwordRequest", request);
            return "redirect:/user/change-password";
        }

        userService.updateMyPassword(userDetails.getUserId(), request);
        ra.addFlashAttribute("successMessage", "비밀번호가 성공적으로 변경되었습니다."); // ✅ 키 통일
        return "redirect:/user/me";
    }


    @GetMapping("/withdraw")
    public String showWithdrawForm(@AuthenticationPrincipal CustomUserDetails userDetails,
                                   Model model,
                                   RedirectAttributes ra) {
        if (userDetails == null) {
            ra.addFlashAttribute("errorMessage", "로그인이 필요한 기능입니다.");
            return "redirect:/auth/login";
        }
        model.addAttribute("activeTab", "withdraw");
        return "userPage/withdraw";
    }

    @PostMapping("/withdraw")
    public String processWithdrawal(@AuthenticationPrincipal CustomUserDetails userDetails,
                                    @RequestParam String currentPassword,
                                    RedirectAttributes ra) {
        if (userDetails == null) {
            ra.addFlashAttribute("errorMessage", "로그인이 필요한 기능입니다.");
            return "redirect:/auth/login";
        }
        userService.withdrawUser(userDetails, currentPassword);
        return "redirect:/auth/login";
    }
    @PostMapping("/api/check-password")
    @ResponseBody
    public Map<String, Object> checkCurrentPassword(
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestParam("currentPassword") String currentPassword
    ) {
        boolean valid = userService.matchesCurrentPassword(user.getUserId(), currentPassword);
        return Map.of("valid", valid);
    }
    }





