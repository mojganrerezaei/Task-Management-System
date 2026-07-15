package com.task.service;

import com.task.domain.dto.request.auth.*;
import com.task.domain.dto.response.ForgotPasswordResponse;
import com.task.domain.dto.response.UserResponse;
import com.task.domain.dto.response.VerifyForgotPasswordAnswerResponse;

public interface AuthService {
    UserResponse register(RegisterRequest request );
    void changePassword( ChangePasswordRequest request );
    UserResponse getCurrentUser();
   // void forgotPassword( ForgotPasswordRequest request );
    //void resetPassword( ResetPasswordRequest request );

    ForgotPasswordResponse forgotPasswordInternal(ForgotPasswordRequest request);
    VerifyForgotPasswordAnswerResponse verifyForgotPasswordAnswer(VerifyForgotPasswordAnswerRequest request);
    void resetPasswordInternal(ResetPasswordRequest request);





}
