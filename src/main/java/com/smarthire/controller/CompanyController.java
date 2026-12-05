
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

import com.smarthire.dto.request.CompanyRequestDto;
import com.smarthire.dto.response.ApiResponse;
import com.smarthire.dto.response.CompanyResponseDto;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.service.CompanyService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    // 1. Create company
    @PostMapping
    public ResponseEntity<ApiResponse<CompanyResponseDto>> createCompany(
            @Valid @RequestBody CompanyRequestDto request) {

        CompanyResponseDto savedCompany =
                companyService.createCompany(request);

        ApiResponse<CompanyResponseDto> response =
                ApiResponse.success("Company created successfully", savedCompany);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 2. Get all companies
    @GetMapping
    public ResponseEntity<ApiResponse<List<CompanyResponseDto>>> getAllCompanies() {

        List<CompanyResponseDto> companies =
                companyService.getAllCompanies();

        ApiResponse<List<CompanyResponseDto>> response =
                ApiResponse.success("Companies fetched successfully", companies);

        return ResponseEntity.ok(response);
    }

    // 3. Get company by ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CompanyResponseDto>> getCompanyById(
            @PathVariable Long id) {

        CompanyResponseDto company = companyService.getCompanyById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Company not found"));

        ApiResponse<CompanyResponseDto> response =
                ApiResponse.success("Company fetched successfully", company);

        return ResponseEntity.ok(response);
    }

    // 4. Update company
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CompanyResponseDto>> updateCompany(
            @PathVariable Long id,
            @Valid @RequestBody CompanyRequestDto request) {

        CompanyResponseDto updatedCompany =
                companyService.updateCompany(id, request);

        ApiResponse<CompanyResponseDto> response =
                ApiResponse.success("Company updated successfully", updatedCompany);

        return ResponseEntity.ok(response);
    }

    // 5. Delete company
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCompany(
            @PathVariable Long id) {

        companyService.deleteCompany(id);

        ApiResponse<Void> response =
                ApiResponse.success("Company deleted successfully", null);

        return ResponseEntity.ok(response);
    }
}
