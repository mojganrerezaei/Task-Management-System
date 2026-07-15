package com.task.domain.dto.request.auth;


import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class VerifyForgotPasswordAnswerRequest {

    @NotBlank
    private String token;
    @NotBlank
    private String answer;

}
