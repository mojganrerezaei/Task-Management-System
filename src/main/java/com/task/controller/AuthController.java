package com.task.controller;



import com.task.domain.dto.request.auth.*;
import com.task.domain.dto.response.ForgotPasswordResponse;
import com.task.domain.dto.response.UserResponse;
import com.task.domain.dto.response.VerifyForgotPasswordAnswerResponse;
import com.task.payload.ApiResponse;
import com.task.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Login / Register / Password Management APIs")
public class AuthController {

    private final AuthService authService;

    // =========================
    // REGISTER
    // =========================
    @PostMapping("/register")
    @Operation(summary = "Register new user")
    public ResponseEntity<ApiResponse<UserResponse>> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        UserResponse response = authService.register(request);

        return ResponseEntity.ok(
                ApiResponse.success("User registered successfully", response)
        );
    }

    // =========================
    // LOGIN (Handled by Spring Security Form Login)
    // =========================
    @PostMapping("/login")
    @Operation(summary = "Login user (handled by Spring Security form login)")
    public ResponseEntity<ApiResponse<String>> login(
            @Valid @RequestBody LoginRequest request
    ) {
        return ResponseEntity.ok(
                ApiResponse.success("Login is handled by Spring Security formLogin", null)
        );
    }

    // =========================
    // CURRENT USER
    // =========================
    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser() {

        UserResponse response = authService.getCurrentUser();

        return ResponseEntity.ok(
                ApiResponse.success(response)
        );
    }

    // =========================
    // CHANGE PASSWORD
    // =========================
    @PostMapping("/change-password")
    @Operation(summary = "Change password for logged-in user")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        authService.changePassword(request);

        return ResponseEntity.ok(
                ApiResponse.success("Password changed successfully", null)
        );
    }

    // =========================
    // 1. FORGOT PASSWORD (INTERNAL)
    // =========================
    @PostMapping("/forgot-password")
    @Operation(summary = "Initiate password reset (Internal: no email)")
    public ResponseEntity<ApiResponse<ForgotPasswordResponse>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {

        ForgotPasswordResponse response = authService.forgotPasswordInternal(request);
        return ResponseEntity.ok(
                ApiResponse.success("Reset request initiated. Please answer the security question.", response)
        );
    }

    // =========================
    // 2. VERIFY SECURITY ANSWER (NEW)
    // =========================
    @PostMapping("/verify-forgot-password-answer")
    @Operation(summary = "Verify security answer to proceed with password reset")
    public ResponseEntity<ApiResponse<VerifyForgotPasswordAnswerResponse>> verifyForgotPasswordAnswer(
            @Valid @RequestBody VerifyForgotPasswordAnswerRequest request) {

        VerifyForgotPasswordAnswerResponse response = authService.verifyForgotPasswordAnswer(request);
        return ResponseEntity.ok(
                ApiResponse.success("Answer verified successfully. You can now reset your password.", response)
        );
    }

    // =========================
    // 3. RESET PASSWORD (FINAL)
    // =========================
    @PostMapping("/reset-password")
    @Operation(summary = "Reset password using the single-use token")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        authService.resetPasswordInternal(request);
        return ResponseEntity.ok(
                ApiResponse.success("Password reset successfully. You can now login.", null)
        );
    }


   /* // =========================
    // FORGOT PASSWORD
    // =========================
    @PostMapping("/forgot-password")
    @Operation(summary = "Request password reset")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request);
        return ResponseEntity.ok(
                ApiResponse.success("Reset password request sent", null)
        );
    }

    // =========================
    // RESET PASSWORD
    // =========================
    @PostMapping("/reset-password")
    @Operation(summary = "Reset password using token")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseEntity.ok(
                ApiResponse.success("Password reset successfully", null)
        );
    }*/



}