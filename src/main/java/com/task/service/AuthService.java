package com.task.service;

import com.task.domain.dto.request.auth.ChangePasswordRequest;
import com.task.domain.dto.request.auth.ForgotPasswordRequest;
import com.task.domain.dto.request.auth.RegisterRequest;
import com.task.domain.dto.request.auth.ResetPasswordRequest;
import com.task.domain.dto.response.UserResponse;

public interface AuthService {
    UserResponse register(RegisterRequest request );
    void changePassword( ChangePasswordRequest request );
    UserResponse getCurrentUser();
    void forgotPassword( ForgotPasswordRequest request );
    void resetPassword( ResetPasswordRequest request );



}
