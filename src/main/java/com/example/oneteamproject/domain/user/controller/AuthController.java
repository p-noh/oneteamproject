package com.example.oneteamproject.domain.user.controller;


import com.example.oneteamproject.domain.user.dto.UserRegisterRequest;
import com.example.oneteamproject.domain.user.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;


    @GetMapping("/register")
    public String registerForm(Model model) {
        // Thymeleaf 폼 바인딩을 위해 빈 객체를 모델에 담습니다.
        if (!model.containsAttribute("userRegisterRequest")) {
            model.addAttribute("userRegisterRequest", new UserRegisterRequest());
        }
        return "auth/register";
    }


    @PostMapping("/register")
    public String register(@Valid UserRegisterRequest request,
                           BindingResult bindingResult, // 유효성 검사 결과
                           RedirectAttributes redirectAttributes, // 리다이렉트 시 데이터 전달
                           Model model) { // Thymeleaf 렌더링 시 데이터 전달

        if (bindingResult.hasErrors()) {
            log.warn("회원가입 폼 유효성 검사 실패: {}", bindingResult.getAllErrors());
            // 에러가 있다면 폼 페이지로 돌아가서 에러 메시지를 표시
            model.addAttribute("userRegisterRequest", request);
            return "auth/register";
        }

        try {
            authService.register(request);

        } catch (IllegalArgumentException e) {
            // 이메일 또는 닉네임 중복 예외 발생 시
            log.warn("회원가입 실패 (중복): {}", e.getMessage());

            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("userRegisterRequest", request); // 입력 데이터 유지

            return "redirect:/auth/register";
        }

        log.info("회원가입 성공: email={}", request.getEmail());
        redirectAttributes.addFlashAttribute("successMessage", "회원가입이 완료되었습니다. 로그인해주세요.");
        return "redirect:/auth/login";
    }


    @GetMapping("/login")
    public String loginForm() {
        return "auth/login";
    }
}