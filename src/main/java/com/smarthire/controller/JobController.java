
package com.smarthire.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

import com.smarthire.dto.request.JobRequestDto;
import com.smarthire.dto.response.ApiResponse;
import com.smarthire.dto.response.JobResponseDto;
import com.smarthire.entity.JobType;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.service.JobService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    // 1. Get all jobs with pagination and sorting
    @GetMapping
    public ResponseEntity<ApiResponse<Page<JobResponseDto>>> getAllJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

    	if (page < 0) {
    	    throw new IllegalArgumentException("Page number cannot be negative");
    	}

    	if (size < 1 || size > 100) {
    	    throw new IllegalArgumentException(
    	            "Page size must be between 1 and 100");
    	}

    	if (!direction.equalsIgnoreCase("asc")
    	        && !direction.equalsIgnoreCase("desc")) {
    	    throw new IllegalArgumentException(
    	            "Sort direction must be either asc or desc");
    	}

    	if (!List.of("id", "title", "location", "salary").contains(sortBy)) {
    	    throw new IllegalArgumentException("Invalid sort field: " + sortBy);
    	}

    	Sort sort = direction.equalsIgnoreCase("desc")
    	        ? Sort.by(sortBy).descending()
    	        : Sort.by(sortBy).ascending();

    	Pageable pageable = PageRequest.of(page, size, sort);

        Page<JobResponseDto> jobs = jobService.getAllJobs(pageable);

        ApiResponse<Page<JobResponseDto>> response =
                ApiResponse.success("Jobs fetched successfully", jobs);

        return ResponseEntity.ok(response);
    }

    // 2. Get job by ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<JobResponseDto>> getJobById(
            @PathVariable Long id) {

        JobResponseDto job = jobService.getJobById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Job not found"));

        ApiResponse<JobResponseDto> response =
                ApiResponse.success("Job fetched successfully", job);

        return ResponseEntity.ok(response);
    }

    // 3. Search jobs by title
    @GetMapping("/search/title")
    public ResponseEntity<ApiResponse<List<JobResponseDto>>> getJobsByTitle(
            @RequestParam String title) {

        List<JobResponseDto> jobs = jobService.getJobsByTitle(title);

        ApiResponse<List<JobResponseDto>> response =
                ApiResponse.success("Jobs fetched by title successfully", jobs);

        return ResponseEntity.ok(response);
    }

    // 4. Search jobs by location
    @GetMapping("/search/location")
    public ResponseEntity<ApiResponse<List<JobResponseDto>>> getJobsByLocation(
            @RequestParam String location) {

        List<JobResponseDto> jobs = jobService.getJobsByLocation(location);

        ApiResponse<List<JobResponseDto>> response =
                ApiResponse.success("Jobs fetched by location successfully", jobs);

        return ResponseEntity.ok(response);
    }

    // 5. Create job
    @PostMapping
    public ResponseEntity<ApiResponse<JobResponseDto>> createJob(
            @Valid @RequestBody JobRequestDto request) {

        JobResponseDto savedJob = jobService.createJob(request);

        ApiResponse<JobResponseDto> response =
                ApiResponse.success("Job created successfully", savedJob);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 6. Update job
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<JobResponseDto>> updateJob(
            @PathVariable Long id,
            @Valid @RequestBody JobRequestDto request) {

        JobResponseDto updatedJob = jobService.updateJob(id, request);

        ApiResponse<JobResponseDto> response =
                ApiResponse.success("Job updated successfully", updatedJob);

        return ResponseEntity.ok(response);
    }
    
 // 7. Close job
    @PutMapping("/{id}/close")
    public ResponseEntity<ApiResponse<JobResponseDto>> closeJob(
            @PathVariable Long id) {

        JobResponseDto closedJob = jobService.closeJob(id);

        ApiResponse<JobResponseDto> response =
                ApiResponse.success("Job closed successfully", closedJob);

        return ResponseEntity.ok(response);
    }
    // 8. Delete job
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteJob(
            @PathVariable Long id) {

        jobService.deleteJob(id);

        ApiResponse<Void> response =
                ApiResponse.success("Job deleted successfully", null);

        return ResponseEntity.ok(response);
    }
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<JobResponseDto>>> filterJobs(

            @RequestParam(required = false) String location,

            @RequestParam(required = false) BigDecimal minSalary,

            @RequestParam(required = false) BigDecimal maxSalary,

            @RequestParam(required = false) Integer minExperience,

            @RequestParam(required = false) Integer maxExperience,

            @RequestParam(required = false) JobType jobType,

            @RequestParam(required = false) Long companyId) {

        List<JobResponseDto> jobs = jobService.filterJobs(
                location,
                minSalary,
                maxSalary,
                minExperience,
                maxExperience,
                jobType,
                companyId
        );

        ApiResponse<List<JobResponseDto>> response =
                ApiResponse.success("Jobs filtered successfully", jobs);

        return ResponseEntity.ok(response);
    }
}
