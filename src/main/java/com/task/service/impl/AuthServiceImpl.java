package com.task.service.impl;


import com.task.domain.dto.request.auth.*;
import com.task.domain.dto.response.ForgotPasswordResponse;
import com.task.domain.dto.response.UserResponse;
import com.task.domain.dto.response.VerifyForgotPasswordAnswerResponse;
import com.task.domain.entity.PasswordResetToken;
import com.task.domain.entity.Role;
import com.task.domain.entity.User;
import com.task.domain.enums.RoleType;
import com.task.domain.mapper.UserMapper;
import com.task.exception.BusinessException;
import com.task.exception.DuplicateResourceException;
import com.task.exception.ResourceNotFoundException;
import com.task.exception.UnauthorizedException;
import com.task.repository.PasswordResetTokenRepository;
import com.task.repository.RoleRepository;
import com.task.repository.UserRepository;
import com.task.security.UserPrincipal;
import com.task.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl
        implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordResetTokenRepository tokenRepository;
    // First inject the email service
    //private final EmailService emailService;

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {throw new BusinessException("Passwords do not match");}
        if (userRepository.existsByUsername(request.getUsername())) {throw new DuplicateResourceException("Username already exists");}
        if (userRepository.existsByEmail(request.getEmail())) {throw new DuplicateResourceException("Email already exists");}
        Role userRole = roleRepository.findByName(RoleType.ROLE_USER).orElseThrow(() -> new ResourceNotFoundException("Default role not found"));
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEnabled(true);
        user.setRole(userRole);
        // --- NEW: Map security fields for internal account recovery ---
        // Storing the question as plain text, but hashing the answer securely via BCrypt
        user.setSecurityQuestion(request.getSecurityQuestion());
        user.setSecurityAnswer(passwordEncoder.encode(request.getSecurityAnswer()));
        User saved = userRepository.save(user);
        return UserMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void changePassword(
            ChangePasswordRequest request
    ) {

        User currentUser =
                getCurrentUserEntity();

        if (!passwordEncoder.matches(
                request.getCurrentPassword(),
                currentUser.getPassword()
        )) {

            throw new BusinessException(
                    "Current password is incorrect"
            );
        }

        if (!request.getNewPassword()
                .equals(
                        request.getConfirmPassword()
                )) {

            throw new BusinessException(
                    "Passwords do not match"
            );
        }

        currentUser.setPassword(
                passwordEncoder.encode(
                        request.getNewPassword()
                )
        );
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser() {

        return UserMapper.toResponse(
                getCurrentUserEntity()
        );
    }


    private User getCurrentUserEntity() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {

            throw new UnauthorizedException(
                    "User is not authenticated"
            );
        }

        Object principal =
                authentication.getPrincipal();

        /*if (!(principal instanceof UserDetails)) {

            throw new UnauthorizedException(
                    "User is not authenticated"
            );
        }*/
        if (principal instanceof UserPrincipal userPrincipal) {

            String username = userPrincipal.getUsername();

            return userRepository.findByUsername(username)
                    .orElseThrow(() ->
                            new UnauthorizedException("User not found"));
        }

        /*String username =
                ((UserDetails) principal)
                        .getUsername();

        return userRepository.findByUsername(
                username
        ).orElseThrow(() ->
                new UnauthorizedException(
                        "Authenticated user not found"
                ));*/
        throw new UnauthorizedException("Invalid authentication principal");
    }




    // --- NEW METHOD: Forgot Password Internal ---
    @Override
    @Transactional
    public ForgotPasswordResponse forgotPasswordInternal(ForgotPasswordRequest request) {
        // 1. Find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + request.getEmail()));

        // 2. Check if user has set a security question
        if (user.getSecurityQuestion() == null || user.getSecurityQuestion().isBlank()) {
            // اگر سوال امنیتی نداشت، این کاربر نمی‌تواند رمز را ریست کند (باید به ادمین مراجعه کند)
            throw new BusinessException("Your account is not configured for self-service password reset. Please contact an administrator.");
        }

        // 3. Generate initial token
        String token = UUID.randomUUID().toString();

        // 4. Create and save the token entity (Expiry: 1 hour)
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(token)
                .expiryDate(LocalDateTime.now().plusHours(1))
                .user(user)
                .build();

        tokenRepository.save(resetToken);

        // 5. Build and return response (Return token and question to frontend)
        ForgotPasswordResponse response = new ForgotPasswordResponse();
        response.setToken(token);
        response.setSecurityQuestion(user.getSecurityQuestion()); // متن سوال را برمی‌گردانیم

        return response;
    }

    // --- NEW METHOD: Verify Answer ---
    @Override
    @Transactional
    public VerifyForgotPasswordAnswerResponse verifyForgotPasswordAnswer(VerifyForgotPasswordAnswerRequest request) {
        // 1. Look up the temporary token
        PasswordResetToken tokenEntity = tokenRepository.findByToken(request.getToken())
                .orElseThrow(() -> new ResourceNotFoundException("Invalid or missing reset session token"));

        // 2. Check expiry
        if (tokenEntity.getExpiryDate().isBefore(LocalDateTime.now())) {
            tokenRepository.delete(tokenEntity);
            throw new BusinessException("Reset session expired. Please start over.");
        }

        // 3. Get user and verify hashed answer
        User user = tokenEntity.getUser();
        if (!passwordEncoder.matches(request.getAnswer(), user.getSecurityAnswer())) {
            throw new BusinessException("Incorrect answer to the security question.");
        }

        // 4. Verification successful!
        // Delete the temporary session token
        tokenRepository.delete(tokenEntity);

        // 5. Create a new, single-use, short-expiry token for the final reset step
        String finalResetToken = UUID.randomUUID().toString();

        // expiry set to short time (e.g., 15 minutes)
        PasswordResetToken singleUseToken = PasswordResetToken.builder()
                .token(finalResetToken)
                .expiryDate(LocalDateTime.now().plusMinutes(15)) // زمان انقضای کوتاه
                .user(user)
                .build();

        tokenRepository.save(singleUseToken);

        // 6. Build and return the final single-use token to frontend
        VerifyForgotPasswordAnswerResponse response = new VerifyForgotPasswordAnswerResponse();
        response.setToken(finalResetToken);

        return response;
    }


    // --- REFACTORED METHOD: Reset Password Internal ---
    @Override
    @Transactional
    public void resetPasswordInternal(ResetPasswordRequest request) {
        // 1. Passwords match check remains
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException("Passwords do not match");
        }

        // 2. Look up the SINGLE-USE token
        PasswordResetToken tokenEntity = tokenRepository.findByToken(request.getToken())
                .orElseThrow(() -> new ResourceNotFoundException("Invalid or missing password reset token"));

        // 3. Expiry check remains
        if (tokenEntity.getExpiryDate().isBefore(LocalDateTime.now())) {
            tokenRepository.delete(tokenEntity);
            throw new BusinessException("Password reset token expired. Please start over.");
        }

        // 4. Update password remains
        User user = tokenEntity.getUser();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));

        // 5. Delete the single-use token (bussiness is over)
        tokenRepository.delete(tokenEntity);
    }




  /*  private User getCurrentUserEntity() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() ) {
            throw new UnauthorizedException(
                    "User is not authenticated");
        }

        String username =
                authentication.getName();

        return userRepository.findByUsername(
                username
        ).orElseThrow(() ->
                new UnauthorizedException(
                        "Authenticated user not found"
                ));
    }
*/


/*    @Override
    public void forgotPassword(ForgotPasswordRequest request) {

    }

    @Override
    public void resetPassword(ResetPasswordRequest request) {

    }*/

 /*   @Override
    @Transactional
    public void forgotPassword(
            ForgotPasswordRequest request
    ) {


        User user =
                userRepository.findByEmail(
                                request.getEmail()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found with email: "
                                                + request.getEmail()
                                ));

        String token =
                UUID.randomUUID().toString();

        PasswordResetToken resetToken =
                PasswordResetToken.builder()
                        .token(token)
                        .expiryDate(
                                LocalDateTime.now()
                                        .plusHours(1)
                        )
                        .user(user)
                        .build();

        tokenRepository.save(resetToken);

        log.info(
                "Password reset token for {} : {}",
                user.getEmail(),
                token
        );


    }*/



/*
    @Override
    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String token = UUID.randomUUID().toString();

        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(token)
                .expiryDate(LocalDateTime.now().plusHours(1))
                .user(user)
                .build();

        tokenRepository.save(resetToken);

// Send the actual email to the user
        emailService.sendResetPasswordEmail(user.getEmail(), token);
    }

*/


/*    @Override
    @Transactional
    public void resetPassword(
            ResetPasswordRequest request
    ) {


        if (!request.getNewPassword()
                .equals(
                        request.getConfirmPassword()
                )) {

            throw new BusinessException(
                    "Passwords do not match"
            );
        }

        PasswordResetToken tokenEntity =
                tokenRepository.findByToken(
                                request.getToken()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Invalid token"
                                ));

        if (tokenEntity.getExpiryDate()
                .isBefore(
                        LocalDateTime.now()
                )) {

            throw new BusinessException(
                    "Token expired"
            );
        }

        User user =
                tokenEntity.getUser();

        user.setPassword(
                passwordEncoder.encode(
                        request.getNewPassword()
                )
        );

        tokenRepository.delete(tokenEntity);


    }*/


}

