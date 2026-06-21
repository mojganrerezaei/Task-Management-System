package com.task.service.impl;


import com.task.domain.dto.request.auth.ChangePasswordRequest;
import com.task.domain.dto.request.auth.ForgotPasswordRequest;
import com.task.domain.dto.request.auth.RegisterRequest;
import com.task.domain.dto.request.auth.ResetPasswordRequest;
import com.task.domain.dto.response.UserResponse;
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

    @Override
    @Transactional
    public UserResponse register(
            RegisterRequest request
    ) {

        if (!request.getPassword()
                .equals(
                        request.getConfirmPassword()
                )) {

            throw new BusinessException(
                    "Passwords do not match"
            );
        }

        if (userRepository.existsByUsername(
                request.getUsername()
        )) {

            throw new DuplicateResourceException(
                    "Username already exists"
            );
        }

        if (userRepository.existsByEmail(
                request.getEmail()
        )) {

            throw new DuplicateResourceException(
                    "Email already exists"
            );
        }

        Role userRole =
                roleRepository.findByName(
                                RoleType.ROLE_USER
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Default role not found"
                                ));

        User user = new User();

        user.setUsername(
                request.getUsername()
        );

        user.setEmail(
                request.getEmail()
        );

        user.setPassword(
                passwordEncoder.encode(
                        request.getPassword()
                )
        );

        user.setEnabled(true);
        user.setRole(userRole);

        User saved =
                userRepository.save(user);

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

    @Override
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


    }


    @Override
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
}

