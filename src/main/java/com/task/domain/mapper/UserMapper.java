package com.task.domain.mapper;

import com.task.domain.dto.request.user.UserCreateRequest;
import com.task.domain.dto.request.user.UserUpdateRequest;
import com.task.domain.dto.response.UserResponse;
import com.task.domain.entity.User;

import java.util.List;

public final class UserMapper {
    private UserMapper() {
    }
    public static UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setEnabled(user.isEnabled());
        // --- NEW: Map the profile image to the response ---
        response.setProfileImage(user.getProfileImage());
        if (user.getRole() != null) {
            response.setRole(user.getRole().getName().name());
        }
        return response;
    }
    public static User toEntity(UserCreateRequest request) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setEnabled(request.isEnabled());
        return user;
    }
    public static void updateEntity(
            User user,
            UserUpdateRequest request
    ) {
        user.setEmail(request.getEmail());
        user.setEnabled(request.isEnabled());
    }
    public static List<UserResponse> toResponseList(List<User> users){
        return users.stream()
                .map(UserMapper::toResponse)
                .toList();
    }

}
