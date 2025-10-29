package com.example.oneteamproject.domain.user.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter; // Setter 추가 (Controller에서 @ModelAttribute 바인딩 시 필요)

@Getter
@Setter // 추가: 폼 데이터 바인딩을 위해 필요
public class PasswordChangeRequest {

    @NotBlank(message = "현재 비밀번호는 필수입니다.")
    private String currentPassword;

    @NotBlank(message = "새 비밀번호는 필수입니다.")
    @Size(min = 8, message = "비밀번호는 8자 이상이어야 합니다.")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,}$",
            message = "비밀번호는 영문, 숫자, 특수문자(@$!%*#?&)를 최소 1개씩 포함해야 합니다.")
    private String newPassword;

    // [추가] 새 비밀번호 확인 필드
    @NotBlank(message = "새 비밀번호 확인은 필수입니다.")
    private String confirmNewPassword;

    // [추가] 클래스 레벨 검증: newPassword와 confirmNewPassword가 일치하는지 확인
    // 메시지는 필요 시 messages.properties 등에 정의할 수 있습니다.
    @AssertTrue(message = "새 비밀번호와 확인 비밀번호가 일치하지 않습니다.")
    public boolean isPasswordConfirmed() {
        // newPassword가 null이 아닐 때만 비교 (null이면 @NotBlank에서 걸림)
        return newPassword == null || newPassword.equals(confirmNewPassword);
    }
}

/*
 * ========================================================================================
 * [ 개념 설명 (PasswordChangeRequest) ]
 *
 * 1. @Getter / @Setter
 * - Lombok 어노테이션으로, 각 필드의 getter와 setter 메서드를 자동으로 생성합니다.
 * - @Setter는 특히 Thymeleaf 폼 데이터를 컨트롤러의 @ModelAttribute 객체로 바인딩할 때 필요합니다.
 *
 * 2. 필드 설명
 * - currentPassword: 사용자가 입력하는 현재 비밀번호 (평문)
 * - newPassword: 사용자가 설정하려는 새 비밀번호 (평문)
 * - confirmNewPassword: 새 비밀번호 확인용 입력 필드 (평문)
 *
 * 3. Validation Annotations (@NotBlank, @Size, @Pattern, @AssertTrue)
 * - @NotBlank: 필드가 null이 아니고, 공백 문자가 아닌 문자를 하나 이상 포함해야 함.
 * - @Size: 문자열의 길이가 지정된 범위(min, max) 안에 있어야 함.
 * - @Pattern: 문자열이 지정된 정규식(regexp)과 일치해야 함. (비밀번호 복잡도 검사)
 * - @AssertTrue: 해당 메서드가 true를 반환해야 유효성 검사를 통과함. (두 비밀번호 일치 여부 검사)
 * - 컨트롤러 메서드의 파라미터에 `@Valid` 어노테이션을 붙이면, 이 검증 규칙들이 자동으로 실행됩니다.
 * - 검증 실패 시 `BindingResult`에 오류 정보가 담기고, `GlobalExceptionHandler`가 400 Bad Request 응답을 생성할 수 있습니다.
 * ========================================================================================
 */
