
package com.smarthire.controller;


import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.smarthire.dto.request.UserRequestDto;
import com.smarthire.dto.request.UserUpdateRequestDto;
import com.smarthire.dto.response.ApiResponse;
import com.smarthire.dto.response.UserResponseDto;
import com.smarthire.entity.Role;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // 1. Register a user
    @PostMapping
    public ResponseEntity<ApiResponse<UserResponseDto>> createUser(
            @Valid @RequestBody UserRequestDto request) {

        UserResponseDto savedUser = userService.createUser(request);

        ApiResponse<UserResponseDto> response =
                ApiResponse.success("User registered successfully", savedUser);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 2. Get all users
    @GetMapping
    public ResponseEntity<ApiResponse<List<UserResponseDto>>> getAllUsers() {

        List<UserResponseDto> users = userService.getAllUsers();

        ApiResponse<List<UserResponseDto>> response =
                ApiResponse.success("Users fetched successfully", users);

        return ResponseEntity.ok(response);
    }
    // 3. Get user by ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponseDto>> getUserById(
            @PathVariable Long id) {

        UserResponseDto user = userService.getUserById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        ApiResponse<UserResponseDto> saved=ApiResponse.success("User Fetched Successfully",user);

        return ResponseEntity.ok(saved);
    }

    // 4. Get users by role
    @GetMapping("/by-role/{role}")
    public ResponseEntity<ApiResponse<List<UserResponseDto>>> getUserByRole(
            @PathVariable Role role) {

        List<UserResponseDto> users = userService.getUserByRole(role);

        ApiResponse<List<UserResponseDto>> response =
                ApiResponse.success("Users fetched by role successfully", users);

        return ResponseEntity.ok(response);
    }

    // 5. Update user profile
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponseDto>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequestDto request) {

        UserResponseDto updatedUser = userService.updateUser(id, request);

        ApiResponse<UserResponseDto> response =
                ApiResponse.success("User updated successfully", updatedUser);

        return ResponseEntity.ok(response);
    }

    // 6. Delete user
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {

        userService.deleteUser(id);

        ApiResponse<Void> response =
                ApiResponse.success("User deleted successfully", null);

        return ResponseEntity.ok(response);
    }
}
