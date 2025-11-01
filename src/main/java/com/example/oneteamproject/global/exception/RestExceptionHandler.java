package com.example.oneteamproject.global.exception;

import com.example.oneteamproject.global.common.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * REST API 전용 예외 핸들러 (JSON 응답)
 * API 패키지에 대해서만 작동함.
 */
@Slf4j
@RestControllerAdvice(basePackages = "com.example.oneteamproject.domain")
public class RestExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusiness(BusinessException e) {
        ErrorCode code = e.getErrorCode();
        String message = e.getMessage() != null ? e.getMessage() : code.getDefaultMessage();

        log.warn("[BusinessException] {} - {}", code.name(), message);
        return ResponseEntity
                .status(code.getStatus())
                .body(ApiResponse.fail(code.name(), message));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneric(Exception e) {
        log.error("[Unhandled Exception]", e);
        return ResponseEntity
                .status(500)
                .body(ApiResponse.fail("INTERNAL_ERROR", "서버 오류가 발생했습니다."));
    }
}

