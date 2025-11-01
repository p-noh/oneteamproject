package com.example.oneteamproject.global.exception;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@ControllerAdvice(annotations = Controller.class)
@Order(2)
public class GlobalExceptionHandler {

    private String back(HttpServletRequest req) {
        String ref = req.getHeader("Referer");
        return (ref == null || ref.isBlank()) ? "/" : ref;
    }

    @ExceptionHandler(BusinessException.class)
    public String handleBusiness(BusinessException e, RedirectAttributes ra, HttpServletRequest req) {
        ErrorCode code = e.getErrorCode();
        log.warn("[BusinessException] {} - {}", code.name(), code.getDefaultMessage());

        log.error("BusinessException: ", e);

        ra.addFlashAttribute("alert", Map.of(
                "type", "warning",
                "code", code.name(),
                "message", code.getDefaultMessage(),
                "exception", e.getMessage()
        ));
        return "redirect:" + back(req);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public String handleValidation(MethodArgumentNotValidException e, RedirectAttributes ra, HttpServletRequest req) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining(", "));

        log.error("Validation Exception: ", e);

        ra.addFlashAttribute("alert", Map.of(
                "type", "danger",
                "code", ErrorCode.VALIDATION_ERROR.name(),
                "message", msg,
                "exception", e.getMessage()  // 예외 메시지
        ));
        return "redirect:" + back(req);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public String handleConstraint(ConstraintViolationException e, RedirectAttributes ra, HttpServletRequest req) {
        // 로그에 상세 메시지 출력
        log.error("ConstraintViolationException: ", e);

        ra.addFlashAttribute("alert", Map.of(
                "type", "danger",
                "code", ErrorCode.VALIDATION_ERROR.name(),
                "message", e.getMessage()
        ));
        return "redirect:" + back(req);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public String handleEntityNotFound(EntityNotFoundException e, RedirectAttributes ra, HttpServletRequest req) {
        log.error("EntityNotFoundException: ", e);

        ra.addFlashAttribute("alert", Map.of(
                "type", "danger",
                "code", ErrorCode.NOT_FOUND.name(),
                "message", e.getMessage()
        ));
        return "redirect:" + back(req);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegalArgument(IllegalArgumentException e, RedirectAttributes ra, HttpServletRequest req) {
        // 로그에 상세 메시지 출력
        log.error("IllegalArgumentException: ", e);

        ra.addFlashAttribute("alert", Map.of(
                "type", "danger",
                "code", ErrorCode.CONFLICT.name(),
                "message", e.getMessage()
        ));
        return "redirect:" + back(req);
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneric(Exception e, RedirectAttributes ra, HttpServletRequest req) {
        log.error("[Unhandled Exception] An unexpected error occurred: ", e);

        log.error("Exception: ", e);

        ra.addFlashAttribute("alert", Map.of(
                "type", "danger",
                "code", ErrorCode.INTERNAL_ERROR.name(),
                "message", ErrorCode.INTERNAL_ERROR.getDefaultMessage(),
                "exception", e.getMessage()  // 예외 메시지
        ));

        return "redirect:/error";
    }
}
