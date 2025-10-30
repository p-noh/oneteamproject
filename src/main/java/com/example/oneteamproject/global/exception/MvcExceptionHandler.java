package com.example.oneteamproject.global.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Slf4j
@ControllerAdvice(annotations = Controller.class)
public class MvcExceptionHandler {

    private String back(HttpServletRequest req) {
        String ref = req.getHeader("Referer");
        return (ref == null || ref.isBlank()) ? "/" : ref;
    }

    @ExceptionHandler(BusinessException.class)
    public String handleBusiness(BusinessException e, HttpServletRequest req, RedirectAttributes ra) {
        log.warn("[Business] {}", e.getMessage());

        // 비즈니스 예외 상세 로그 출력
        log.error("BusinessException: ", e);

        ra.addFlashAttribute("errorMessage", e.getMessage());
        return "redirect:" + back(req);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public String handleBind(MethodArgumentNotValidException e, HttpServletRequest req, RedirectAttributes ra) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .reduce((a, b) -> a + ", " + b).orElse("입력값을 확인해주세요.");

        log.error("MethodArgumentNotValidException: ", e);

        ra.addFlashAttribute("errorMessage", msg);
        return "redirect:" + back(req);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegal(IllegalArgumentException e, HttpServletRequest req, RedirectAttributes ra) {
        log.error("IllegalArgumentException: ", e);

        ra.addFlashAttribute("errorMessage", e.getMessage());
        return "redirect:" + back(req);
    }

    @ExceptionHandler(Exception.class)
    public String handleEtc(Exception e, HttpServletRequest req, RedirectAttributes ra) {
        log.error("[Unhandled]", e);

        log.error("Unhandled Exception: ", e);

        ra.addFlashAttribute("errorMessage", "처리 중 오류가 발생했습니다.");
        return "redirect:" + back(req);
    }
}
