package com.task.service;


import com.task.domain.dto.request.user.UserCreateRequest;
import com.task.domain.dto.request.user.UserUpdateRequest;
import com.task.domain.dto.response.UserResponse;

import java.util.List;

public interface UserService {
    UserResponse createUser(UserCreateRequest request);

    UserResponse updateUser(Long userId, UserUpdateRequest request);

    void deleteUser(Long userId);

    UserResponse getUserById(Long userId);

    List<UserResponse> getAllUsers();

    void enableUser(Long userId);

    void disableUser(Long userId);// --- NEW: Method for profile image handling ---
    UserResponse updateProfileImage(Long userId, String base64Image);

}

