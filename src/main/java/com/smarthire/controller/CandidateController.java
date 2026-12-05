
package com.smarthire.controller;

import java.io.IOException;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.smarthire.dto.request.CandidateRequestDto;
import com.smarthire.dto.request.CandidateUpdateRequestDto;
import com.smarthire.dto.response.ApiResponse;
import com.smarthire.dto.response.CandidateDashboardResponseDto;
import com.smarthire.dto.response.CandidateResponseDto;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.service.CandidateService;

import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
@RestController
@RequestMapping("/api/candidates")
public class CandidateController {

    private final CandidateService candidateService;

    public CandidateController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    // 1. Create candidate
    @PostMapping
    public ResponseEntity<ApiResponse<CandidateResponseDto>> createCandidate(
            @Valid @RequestBody CandidateRequestDto request) {

        CandidateResponseDto candidate =
                candidateService.createCandidate(request);

        ApiResponse<CandidateResponseDto> response =
                ApiResponse.success("Candidate created successfully", candidate);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 2. Get all candidates
    @GetMapping
    public ResponseEntity<ApiResponse<List<CandidateResponseDto>>> getAllCandidates() {

        List<CandidateResponseDto> candidates =
                candidateService.getAllCandidates();

        ApiResponse<List<CandidateResponseDto>> response =
                ApiResponse.success("Candidates fetched successfully", candidates);

        return ResponseEntity.ok(response);
    }

    // 3. Get candidate by ID
    @GetMapping("/{id:\\\\d+}")
    public ResponseEntity<ApiResponse<CandidateResponseDto>> getCandidateById(
            @PathVariable Long id) {

        CandidateResponseDto candidate = candidateService
                .getCandidateById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Candidate not found"));

        ApiResponse<CandidateResponseDto> response =
                ApiResponse.success("Candidate fetched successfully", candidate);

        return ResponseEntity.ok(response);
    }

    // 4. Get candidate by User ID
    @GetMapping("/by-user/{userId}")
    public ResponseEntity<ApiResponse<CandidateResponseDto>> getCandidateByUserId(
            @PathVariable Long userId) {

        CandidateResponseDto candidate = candidateService
                .getCandidateByUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Candidate not found"));

        ApiResponse<CandidateResponseDto> response =
                ApiResponse.success("Candidate fetched successfully by user ID", candidate);

        return ResponseEntity.ok(response);
    }

    // 5. Update candidate
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CandidateResponseDto>> updateCandidate(
            @PathVariable Long id,
            @Valid @RequestBody CandidateUpdateRequestDto request) {

        CandidateResponseDto updatedCandidate =
                candidateService.updateCandidate(id, request);

        ApiResponse<CandidateResponseDto> response =
                ApiResponse.success("Candidate updated successfully", updatedCandidate);

        return ResponseEntity.ok(response);
    }

    // 6. Delete candidate
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCandidate(
            @PathVariable Long id) {

        candidateService.deleteCandidate(id);

        ApiResponse<Void> response =
                ApiResponse.success("Candidate deleted successfully", null);

        return ResponseEntity.ok(response);
    }
    
 // 7. Candidate Dashboard
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<CandidateDashboardResponseDto>>
            get_CandidateDashboard() {

        CandidateDashboardResponseDto dashboard =
                candidateService.getCandidateDashboard();

        ApiResponse<CandidateDashboardResponseDto> response =
                ApiResponse.success(
                        "Candidate dashboard fetched successfully",
                        dashboard);

        return ResponseEntity.ok(response);
    }
    
 // 8. Upload candidate resume
    @PostMapping("/resume")
    public ResponseEntity<ApiResponse<String>> uploadResume(
            @RequestParam("file") MultipartFile file) throws IOException {

        String filename = candidateService.uploadResume(file);

        ApiResponse<String> response =
                ApiResponse.success(
                        "Resume uploaded successfully",
                        filename);

        return ResponseEntity.ok(response);
    }
 // 9. Download candidate resume
    @GetMapping("/resume")
    public ResponseEntity<Resource> downloadResume() {

        Resource resume = candidateService.downloadResume();

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + resume.getFilename() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resume);
    }
 // 10. Replace candidate resume
    @PutMapping("/resume")
    public ResponseEntity<ApiResponse<String>> replaceResume(
            @RequestParam("file") MultipartFile file) throws IOException {

        String filename = candidateService.replaceResume(file);

        ApiResponse<String> response =
                ApiResponse.success(
                        "Resume replaced successfully",
                        filename);

        return ResponseEntity.ok(response);
    }
 // 11. Delete candidate resume
    @DeleteMapping("/resume")
    public ResponseEntity<ApiResponse<Void>> deleteResume()
            throws IOException {

        candidateService.deleteResume();

        ApiResponse<Void> response =
                ApiResponse.success(
                        "Resume deleted successfully", null);

        return ResponseEntity.ok(response);
    }
}
