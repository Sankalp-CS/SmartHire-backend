package com.smarthire.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.smarthire.dto.request.CompanyRequestDto;
import com.smarthire.dto.response.CompanyResponseDto;
import com.smarthire.entity.Company;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.repository.CompanyRepository;

@Service
public class CompanyService {

    private final CompanyRepository companyRepo;

    public CompanyService(CompanyRepository companyRepo) {
        this.companyRepo = companyRepo;
    }

    // 1. Get all companies
    public List<CompanyResponseDto> getAllCompanies() {
        return companyRepo.findAll()
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    // 2. Get company by ID
    public Optional<CompanyResponseDto> getCompanyById(Long id) {
        return companyRepo.findById(id)
                .map(this::convertToDto);
    }

    // 3. Create company
    public CompanyResponseDto createCompany(CompanyRequestDto request) {

        if (request == null) {
            throw new IllegalArgumentException("Company details are required");
        }

        Company company = new Company();

        company.setName(request.getName());
        company.setWebsite(request.getWebsite());
        company.setDescription(request.getDescription());

        Company savedCompany = companyRepo.save(company);

        return convertToDto(savedCompany);
    }

    // 4. Check whether company exists
    public boolean companyExists(Long id) {
        return companyRepo.existsById(id);
    }

    // 5. Update company
    public CompanyResponseDto updateCompany(Long id, CompanyRequestDto request) {

        if (request == null) {
            throw new IllegalArgumentException("Company details are required");
        }

        Company existingCompany = companyRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));

        if (request.getName() != null) {
            existingCompany.setName(request.getName());
        }

        if (request.getWebsite() != null) {
            existingCompany.setWebsite(request.getWebsite());
        }

        if (request.getDescription() != null) {
            existingCompany.setDescription(request.getDescription());
        }

        Company updatedCompany = companyRepo.save(existingCompany);

        return convertToDto(updatedCompany);
    }

    // 6. Delete company
    public void deleteCompany(Long id) {

        Company existingCompany = companyRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));

        companyRepo.delete(existingCompany);
    }

    // Convert Entity to Response DTO
    private CompanyResponseDto convertToDto(Company company) {

        return new CompanyResponseDto(
                company.getId(),
                company.getName(),
                company.getWebsite(),
                company.getDescription()
        );
    }
}