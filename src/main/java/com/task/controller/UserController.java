package com.task.controller;



import com.task.domain.dto.request.user.UserCreateRequest;
import com.task.domain.dto.request.user.UserUpdateRequest;
import com.task.domain.dto.response.UserResponse;
import com.task.payload.ApiResponse;
import com.task.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "APIs for managing users")
public class UserController {

    private final UserService userService;

    // =========================
    // CREATE USER
    // =========================
    @PostMapping("/create-user")
    @Operation(summary = "Create new user")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(
            @Valid @RequestBody UserCreateRequest request
    ) {
        UserResponse response = userService.createUser(request);

        return ResponseEntity.ok(
                ApiResponse.success("User created successfully", response)
        );
    }

    // =========================
    // UPDATE USER
    // =========================
    @PutMapping("/update-user/{userId}")
    @Operation(summary = "Update existing user")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long userId,
            @Valid @RequestBody UserUpdateRequest request
    ) {
        UserResponse response = userService.updateUser(userId, request);

        return ResponseEntity.ok(
                ApiResponse.success("User updated successfully", response)
        );
    }

    // =========================
    // GET BY ID
    // =========================
    @GetMapping("/get-user-by-id/{userId}")
    @Operation(summary = "Get user by ID")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(
            @PathVariable Long userId
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(userService.getUserById(userId))
        );
    }

    // =========================
    // GET ALL USERS
    // =========================
    @GetMapping("/get-all-users")
    @Operation(summary = "Get all users")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        return ResponseEntity.ok(
                ApiResponse.success(userService.getAllUsers())
        );
    }

    // =========================
    // ENABLE USER
    // =========================
    @PatchMapping("/enable-user/{userId}/enable")
    @Operation(summary = "Enable user account")
    public ResponseEntity<ApiResponse<Void>> enableUser(
            @PathVariable Long userId
    ) {
        userService.enableUser(userId);

        return ResponseEntity.ok(
                ApiResponse.success("User enabled successfully", null)
        );
    }

    // =========================
    // DISABLE USER
    // =========================
    @PatchMapping("/disable-user/{userId}/disable")
    @Operation(summary = "Disable user account")
    public ResponseEntity<ApiResponse<Void>> disableUser(
            @PathVariable Long userId
    ) {
        userService.disableUser(userId);

        return ResponseEntity.ok(
                ApiResponse.success("User disabled successfully", null)
        );
    }

    // =========================
    // DELETE USER
    // =========================
    @DeleteMapping("/delete-user/{userId}")
    @Operation(summary = "Delete user")
    public ResponseEntity<ApiResponse<Void>> deleteUser(
            @PathVariable Long userId
    ) {
        userService.deleteUser(userId);

        return ResponseEntity.ok(
                ApiResponse.success("User deleted successfully", null)
        );
    }
// در UserController.java

    @PostMapping("/{userId}/profile-image")
    @Operation(summary = "Upload profile picture")
    public ResponseEntity<ApiResponse<UserResponse>> uploadProfileImage(
            @PathVariable Long userId,
            @RequestBody String base64Image
    ) {
        return ResponseEntity.ok(
                ApiResponse.success("Image updated", userService.updateProfileImage(userId, base64Image))
        );
    }

    @DeleteMapping("/{userId}/profile-image")
    @Operation(summary = "Remove profile picture")
    public ResponseEntity<ApiResponse<UserResponse>> removeProfileImage(
            @PathVariable Long userId
    ) {
        return ResponseEntity.ok(
                ApiResponse.success("Image removed", userService.updateProfileImage(userId, null))
        );
    }




}
