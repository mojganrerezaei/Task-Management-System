package com.task.domain.dto.response;



import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ForgotPasswordResponse {
    private String token; // Temporary token for the answer verification stage
    private String securityQuestion; // Text of the user's security question
}
