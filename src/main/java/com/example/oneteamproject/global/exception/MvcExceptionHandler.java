package com.example.oneteamproject.global.exception;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.stream.Collectors;

@Slf4j
@ControllerAdvice(annotations = Controller.class)
public class MvcExceptionHandler {

    private String back(HttpServletRequest req) {
        String ref = req.getHeader("Referer");
        return (ref == null || ref.isBlank()) ? "/" : ref;
    }

    // 1. BusinessException (서비스 예외)
    @ExceptionHandler(BusinessException.class)
    public String handleBusiness(BusinessException e, HttpServletRequest req, RedirectAttributes ra) {
        ErrorCode code = e.getErrorCode();
        log.warn("[BusinessException] {} - {}", code.name(), code.getDefaultMessage(), e);

        ra.addFlashAttribute("warnMessage", code.getDefaultMessage()); // 👈 'warnMessage'로 변경
        return "redirect:" + back(req);
    }

    // 2. @Valid 실패 시 (@ModelAttribute)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public String handleValidation(MethodArgumentNotValidException e, HttpServletRequest req, RedirectAttributes ra) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining(", "));

        log.warn("[ValidationException] {}", msg, e);
        ra.addFlashAttribute("errorMessage", msg); // 👈 'errorMessage'로 변경
        return "redirect:" + back(req);
    }


    @ExceptionHandler(ConstraintViolationException.class)
    public String handleConstraint(ConstraintViolationException e, HttpServletRequest req, RedirectAttributes ra) {
        log.warn("[ValidationException] {}", e.getMessage(), e);

        ra.addFlashAttribute("errorMessage", e.getMessage()); // 👈 'errorMessage'로 변경
        return "redirect:" + back(req);
    }


    @ExceptionHandler(EntityNotFoundException.class)
    public String handleEntityNotFound(EntityNotFoundException e, HttpServletRequest req, RedirectAttributes ra) {
        log.warn("[EntityNotFoundException] {}", e.getMessage(), e);

        ra.addFlashAttribute("errorMessage", e.getMessage()); // 👈 'errorMessage'로 변경
        return "redirect:" + back(req);
    }

    // 5. IllegalArgumentException
    // 💡 변경: 'alert' 대신 'errorMessage' 사용
    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegalArgument(IllegalArgumentException e, HttpServletRequest req, RedirectAttributes ra) {
        log.warn("[IllegalArgumentException] {}", e.getMessage(), e);

        ra.addFlashAttribute("errorMessage", e.getMessage()); // 👈 'errorMessage'로 변경
        return "redirect:" + back(req);
    }

    // 6. 처리하지 못한 모든 예외
    @ExceptionHandler(Exception.class)
    public String handleGeneric(Exception e, RedirectAttributes ra) {
        log.error("[Unhandled Exception]", e);

        ra.addFlashAttribute("errorMessage", "처리 중 오류가 발생했습니다."); // 👈 'errorMessage'로 변경
        return "redirect:/error";
    }
}