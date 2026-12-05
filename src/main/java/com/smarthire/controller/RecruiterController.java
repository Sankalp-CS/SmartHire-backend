
package com.smarthire.controller;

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

import com.smarthire.dto.request.RecruiterRequestDto;
import com.smarthire.dto.request.RecruiterUpdateRequestDto;
import com.smarthire.dto.response.ApiResponse;
import com.smarthire.dto.response.RecruiterDashboardResponseDto;
import com.smarthire.dto.response.RecruiterResponseDto;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.service.RecruiterService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/recruiters")
public class RecruiterController {

    private final RecruiterService recruiterService;

    public RecruiterController(RecruiterService recruiterService) {
        this.recruiterService = recruiterService;
    }

    // 1. Create recruiter
    @PostMapping
    public ResponseEntity<ApiResponse<RecruiterResponseDto>> createRecruiter(
            @Valid @RequestBody RecruiterRequestDto request) {

        RecruiterResponseDto recruiter =
                recruiterService.createRecruiter(request);

        ApiResponse<RecruiterResponseDto> response =
                ApiResponse.success("Recruiter created successfully", recruiter);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 2. Get recruiter by ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RecruiterResponseDto>> getRecruiterById(
            @PathVariable Long id) {

        RecruiterResponseDto recruiter = recruiterService
                .getRecruiterById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Recruiter not found"));

        ApiResponse<RecruiterResponseDto> response =
                ApiResponse.success("Recruiter fetched successfully", recruiter);

        return ResponseEntity.ok(response);
    }

    // 3. Get recruiter by User ID
    @GetMapping("/by-user/{userId}")
    public ResponseEntity<ApiResponse<RecruiterResponseDto>> getRecruiterByUserId(
            @PathVariable Long userId) {

        RecruiterResponseDto recruiter = recruiterService
                .getRecruiterByUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Recruiter not found"));

        ApiResponse<RecruiterResponseDto> response =
                ApiResponse.success("Recruiter fetched successfully by user ID", recruiter);

        return ResponseEntity.ok(response);
    }

    // 4. Update recruiter
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<RecruiterResponseDto>> updateRecruiter(
            @PathVariable Long id,
            @Valid @RequestBody RecruiterUpdateRequestDto request) {

        RecruiterResponseDto updatedRecruiter =
                recruiterService.updateRecruiter(id, request);

        ApiResponse<RecruiterResponseDto> response =
                ApiResponse.success("Recruiter updated successfully", updatedRecruiter);

        return ResponseEntity.ok(response);
    }

    // 5. Delete recruiter
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteRecruiter(
            @PathVariable Long id) {

        recruiterService.deleteRecruiter(id);

        ApiResponse<Void> response =
                ApiResponse.success("Recruiter deleted successfully", null);

        return ResponseEntity.ok(response);
    }
 // 6. Get recruiter dashboard
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<RecruiterDashboardResponseDto>>
            getRecruiterDashboard() {

        RecruiterDashboardResponseDto dashboard =
                recruiterService.getRecruiterDashboard();

        ApiResponse<RecruiterDashboardResponseDto> response =
                ApiResponse.success(
                        "Recruiter dashboard fetched successfully",
                        dashboard
                );

        return ResponseEntity.ok(response);
    }
}
