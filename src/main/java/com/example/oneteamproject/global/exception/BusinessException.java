package com.example.oneteamproject.global.exception;

import lombok.Getter;

/** 서비스 계층 공통 예외 */
@Getter
public class BusinessException extends RuntimeException {
    private final ErrorCode errorCode;
    private final Object[] messageArgs;


    public BusinessException(ErrorCode errorCode, Object... messageArgs) {
        // 💡 변경: messageArgs가 있으면 String.format을 실행
        super( (messageArgs != null && messageArgs.length > 0)
                ? String.format(errorCode.getDefaultMessage(), messageArgs)
                : errorCode.getDefaultMessage() );

        this.errorCode = errorCode;
        this.messageArgs = messageArgs;
    }

    public BusinessException(ErrorCode errorCode, String message) {
        super(message != null ? message : errorCode.getDefaultMessage());
        this.errorCode = errorCode;
        this.messageArgs = null;
    }

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getDefaultMessage());
        this.errorCode = errorCode;
        this.messageArgs = null;
    }

}
