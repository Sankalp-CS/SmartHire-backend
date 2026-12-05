
package com.smarthire.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.smarthire.dto.request.SavedJobRequestDto;
import com.smarthire.dto.response.SavedJobResponseDto;
import com.smarthire.service.SavedJobService;

@RestController
@RequestMapping("/api/saved-jobs")
public class SavedJobController {

    private final SavedJobService savedJobService;

    public SavedJobController(SavedJobService savedJobService) {
        this.savedJobService = savedJobService;
    }

    // 1. Save a job
    @PostMapping
    public ResponseEntity<SavedJobResponseDto> saveJob(
            @Valid @RequestBody SavedJobRequestDto request) {

        SavedJobResponseDto response =
                savedJobService.saveJob(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // 2. Get saved jobs by candidate ID
    @GetMapping("/candidate/{candidateId}")
    public ResponseEntity<List<SavedJobResponseDto>> getSavedJobs(
            @PathVariable Long candidateId) {

        return ResponseEntity.ok(
                savedJobService.getSavedJobs(candidateId));
    }

    // 3. Remove a saved job
    @DeleteMapping("/{savedJobId}")
    public ResponseEntity<Void> removeSavedJob(
            @PathVariable Long savedJobId) {

        savedJobService.removeSavedJob(savedJobId);

        return ResponseEntity.noContent().build();
    }
}
