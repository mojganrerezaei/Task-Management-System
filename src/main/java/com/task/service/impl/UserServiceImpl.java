package com.task.service.impl;

import com.task.domain.dto.request.user.UserCreateRequest;
import com.task.domain.dto.request.user.UserUpdateRequest;
import com.task.domain.dto.response.UserResponse;
import com.task.domain.entity.Role;
import com.task.domain.entity.User;
import com.task.domain.mapper.UserMapper;
import com.task.exception.DuplicateResourceException;
import com.task.exception.ResourceNotFoundException;
import com.task.repository.RoleRepository;
import com.task.repository.UserRepository;
import com.task.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl
        implements UserService {


    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

//    @Override
//    @Transactional
//    public UserResponse createUser(UserCreateRequest request) {
//        if (userRepository.existsByUsername(request.getUsername())) {
//            throw new DuplicateResourceException("Username already exists");}
//        if (userRepository.existsByEmail(request.getEmail())) {throw new DuplicateResourceException("Email already exists");}
//        Role role = roleRepository.findById(request.getRoleId()).orElseThrow(() -> new ResourceNotFoundException("Role not found"));
//        User user = UserMapper.toEntity(request);
//        user.setPassword(passwordEncoder.encode(request.getPassword()));
//        user.setRole(role);
//        User saved = userRepository.save(user);
//        return UserMapper.toResponse(saved);
//    }

    @Override
    @Transactional
    public UserResponse createUser(UserCreateRequest request) {
        // ۱. بررسی سریع با استفاده از کش یا کوئری‌های ایندکس شده
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already exists");
        }

        Role role = roleRepository.findById(request.getRoleId())
                .orElseThrow(() -> new ResourceNotFoundException("Role not found"));

        User user = UserMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(role);

        try {
            User saved = userRepository.saveAndFlush(user); // استفاده از saveAndFlush برای اعمال آنی و آزاد شدن کانکشن
            return UserMapper.toResponse(saved);
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            // اگر به هر دلیلی دیتابیس قفل بود یا دیتای تکراری از سد شرط‌ها عبور کرد
            throw new DuplicateResourceException("Username or Email already exists in database context");
        }
    }


    @Override
    @Transactional
    public UserResponse updateUser(
            Long userId,
            UserUpdateRequest request
    ) {

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                ));

        Role role =
                roleRepository.findById(
                                request.getRoleId()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Role not found"
                                ));

        UserMapper.updateEntity(
                user,
                request
        );

        user.setRole(role);

        return UserMapper.toResponse(user);
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                ));

        userRepository.delete(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(
            Long userId
    ) {

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                ));

        return UserMapper.toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(UserMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public void enableUser(Long userId) {

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                ));

        user.setEnabled(true);
    }

    @Override
    @Transactional
    public void disableUser(Long userId) {

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                ));

        user.setEnabled(false);
    }


    // ... existing methods (enableUser, disableUser, etc.)

    @Override
    @Transactional
    public UserResponse updateProfileImage(Long userId, String base64Image) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Update the entity with the new Base64 string (or null if deleting)
        user.setProfileImage(base64Image);

        // Map and return the updated user
        return UserMapper.toResponse(user);
    }





}
