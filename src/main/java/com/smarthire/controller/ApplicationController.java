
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

import com.smarthire.dto.request.ApplicationRequestDto;
import com.smarthire.dto.request.ApplicationUpdateRequestDto;
import com.smarthire.dto.response.ApiResponse;
import com.smarthire.dto.response.ApplicationResponseDto;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.service.ApplicationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    // 1. Get all applications
    @GetMapping
    public ResponseEntity<ApiResponse<List<ApplicationResponseDto>>> getAllApplications() {

        List<ApplicationResponseDto> applications =
                applicationService.getAllApplications();

        ApiResponse<List<ApplicationResponseDto>> response =
                ApiResponse.success("Applications fetched successfully", applications);

        return ResponseEntity.ok(response);
    }

    // 2. Get application by ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ApplicationResponseDto>> getApplicationById(
            @PathVariable Long id) {

        ApplicationResponseDto application = applicationService
                .getApplicationById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Application not found"));

        ApiResponse<ApplicationResponseDto> response =
                ApiResponse.success("Application fetched successfully", application);

        return ResponseEntity.ok(response);
    }

    // 3. Get applications by candidate ID
    @GetMapping("/by-candidate/{candidateId}")
    public ResponseEntity<ApiResponse<List<ApplicationResponseDto>>> getApplicationsByCandidateId(
            @PathVariable Long candidateId) {

        List<ApplicationResponseDto> applications =
                applicationService.getApplicationsByCandidateId(candidateId);

        ApiResponse<List<ApplicationResponseDto>> response =
                ApiResponse.success(
                        "Applications fetched by candidate ID successfully",
                        applications);

        return ResponseEntity.ok(response);
    }

    // 4. Get applications by job ID
    @GetMapping("/by-job/{jobId}")
    public ResponseEntity<ApiResponse<List<ApplicationResponseDto>>> getApplicationsByJobId(
            @PathVariable Long jobId) {

        List<ApplicationResponseDto> applications =
                applicationService.getApplicationsByJobId(jobId);

        ApiResponse<List<ApplicationResponseDto>> response =
                ApiResponse.success(
                        "Applications fetched by job ID successfully",
                        applications);

        return ResponseEntity.ok(response);
    }

    // 5. Apply for a job
    @PostMapping
    public ResponseEntity<ApiResponse<ApplicationResponseDto>> applyForJob(
            @Valid @RequestBody ApplicationRequestDto request) {

        ApplicationResponseDto application =
                applicationService.applyForJob(request);

        ApiResponse<ApplicationResponseDto> response =
                ApiResponse.success("Job application submitted successfully", application);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 6. Update application
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ApplicationResponseDto>> updateApplication(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationUpdateRequestDto request) {

        ApplicationResponseDto updatedApplication =
                applicationService.updateApplication(id, request);

        ApiResponse<ApplicationResponseDto> response =
                ApiResponse.success(
                        "Application updated successfully",
                        updatedApplication);

        return ResponseEntity.ok(response);
    }

    // 7. Delete application
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteApplication(
            @PathVariable Long id) {

        applicationService.deleteApplication(id);

        ApiResponse<Void> response =
                ApiResponse.success("Application deleted successfully", null);

        return ResponseEntity.ok(response);
    }
}
