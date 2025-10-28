package com.example.oneteamproject.domain.user.dto;


import com.example.oneteamproject.domain.user.Gender;
import com.example.oneteamproject.domain.user.SkinType;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
public class UserRegisterRequest {

    @NotBlank(message = "이메일은 필수입니다.")
    @Email(message = "이메일 형식이 올바르지 않습니다")
    private String email;


    @NotBlank
    @Size(min = 8, message = "비밀번호는 8자 이상이어야 합니다")
    //정규식 의미: 최소 1개의 영문자가 포함되어야하고 1개이상의 숫자 포함, 1개이상의 특수문자 포함한 최소 8자의 비밀번호
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&])[A-Za-z\\d@$!%*#?&]{8,}$",
            message = "비밀번호는 영문, 숫자, 특수문자(@$!%*#?&)를 최소 1개씩 포함해야 합니다.")
    private String password;


    @NotBlank
    private String  userName;

    @NotBlank
    private String nickName;

    @NotNull(message = "생년월일은 필수입니다")// String이면 NotBlank, 다른 타입은 Notnull(null만 허용안함)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthDate;


    private Gender gender; //선택사항 nullable

    private SkinType skinType; //선택사항 nullable


}

