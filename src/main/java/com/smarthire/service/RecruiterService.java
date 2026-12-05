package com.smarthire.service;

import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.smarthire.dto.request.RecruiterRequestDto;
import com.smarthire.dto.request.RecruiterUpdateRequestDto;
import com.smarthire.dto.response.RecruiterDashboardResponseDto;
import com.smarthire.dto.response.RecruiterResponseDto;
import com.smarthire.entity.ApplicationStatus;
import com.smarthire.entity.Company;
import com.smarthire.entity.JobStatus;
import com.smarthire.entity.Recruiter;
import com.smarthire.entity.Role;
import com.smarthire.entity.User;
import com.smarthire.exception.DuplicateResourceException;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.repository.ApplicationRepository;
import com.smarthire.repository.CompanyRepository;
import com.smarthire.repository.JobRepository;
import com.smarthire.repository.RecruiterRepository;
import com.smarthire.repository.UserRepository;
import com.smarthire.security.CustomUserDetails;

@Service
public class RecruiterService {

    private final RecruiterRepository recruiterRepo;
    private final UserRepository userRepo;
    private final CompanyRepository companyRepo;
    private final JobRepository jobRepo;
    private final ApplicationRepository applicationRepo;

    public RecruiterService(
            RecruiterRepository recruiterRepo,
            UserRepository userRepo,
            CompanyRepository companyRepo,
            JobRepository jobRepo,
            ApplicationRepository applicationRepo) {

        this.recruiterRepo = recruiterRepo;
        this.userRepo = userRepo;
        this.companyRepo = companyRepo;
        this.jobRepo=jobRepo;
        this.applicationRepo=applicationRepo;
    }

    // 1. Get recruiter by User ID
    public Optional<RecruiterResponseDto> getRecruiterByUserId(Long userId) {

        Long loggedInUserId = getLoggedInUserId();

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin && !loggedInUserId.equals(userId)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You are not authorized to access this recruiter profile");
        }

        return recruiterRepo.findByUserId(userId)
                .map(this::convertToDto);
    }

    // 2. Create recruiter
    public RecruiterResponseDto createRecruiter(RecruiterRequestDto request) {
    	verifyAdminAccess();
        if (request == null || request.getUserId() == null
                || request.getCompanyId() == null) {
            throw new IllegalArgumentException(
                    "User ID and Company ID are required");
        }

        User user = userRepo.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Company company = companyRepo.findById(request.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));

        if (user.getRole() != Role.RECRUITER) {
            throw new IllegalArgumentException(
                    "User must have RECRUITER role");
        }

        if (recruiterRepo.findByUserId(user.getId()).isPresent()) {
            throw new DuplicateResourceException(
                    "Recruiter profile already exists for this user");
        }

        Recruiter recruiter = new Recruiter();

        recruiter.setUser(user);
        recruiter.setCompany(company);
        recruiter.setDesignation(request.getDesignation());

        Recruiter savedRecruiter = recruiterRepo.save(recruiter);

        return convertToDto(savedRecruiter);
    }

    // 3. Get recruiter by ID
    public Optional<RecruiterResponseDto> getRecruiterById(Long id) {

        verifyRecruiterOwnership(id);

        return recruiterRepo.findById(id)
                .map(this::convertToDto);
    }

    // 4. Update recruiter
    public RecruiterResponseDto updateRecruiter(
            Long id, RecruiterUpdateRequestDto request) {
    	verifyRecruiterOwnership(id);

        if (request == null) {
            throw new IllegalArgumentException(
                    "Update details are required");
        }

        Recruiter existingRecruiter = recruiterRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter not found"));

        if (request.getFullname() != null) {
            existingRecruiter.getUser()
                    .setFullname(request.getFullname());
        }

        if (request.getDesignation() != null) {
            existingRecruiter.setDesignation(request.getDesignation());
        }

        Recruiter updatedRecruiter = recruiterRepo.save(existingRecruiter);

        return convertToDto(updatedRecruiter);
    }

    // 5. Delete recruiter
    public void deleteRecruiter(Long id) {
    	verifyAdminAccess();
    	verifyRecruiterOwnership(id);

        Recruiter existingRecruiter = recruiterRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter not found"));

        recruiterRepo.delete(existingRecruiter);
    }

    // 6. Convert Entity to Response DTO
    private RecruiterResponseDto convertToDto(Recruiter recruiter) {

        return new RecruiterResponseDto(
                recruiter.getId(),
                recruiter.getUser().getId(),
                recruiter.getUser().getFullname(),
                recruiter.getUser().getEmail(),
                recruiter.getDesignation(),
                recruiter.getCompany().getId()
        );
    }
    
    public RecruiterDashboardResponseDto getRecruiterDashboard() {
    	
    	    System.out.println(">>> RECRUITER DASHBOARD METHOD CALLED <<<");

    	    
        Long userId = getLoggedInUserId();

        // Verify that the logged-in user has a recruiter profile
        recruiterRepo.findByUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Recruiter profile not found"));

        long totalJobs =
                jobRepo.countByRecruiter_User_Id(userId);

        long activeJobs =
                jobRepo.countRecruiterJobsByStatus(
                        userId, JobStatus.OPEN.name());
        
        System.out.println("DEBUG userId = " + userId);
        System.out.println("DEBUG activeJobs = " + activeJobs);

        long totalApplications =
                applicationRepo.countByJob_Recruiter_User_Id(userId);

        long shortlistedCandidates =
                applicationRepo.countByJob_Recruiter_User_IdAndStatus(
                        userId, ApplicationStatus.SHORTLISTED);

        return new RecruiterDashboardResponseDto(
                totalJobs,
                activeJobs,
                totalApplications,
                shortlistedCandidates
        );
    }
    private Long getLoggedInUserId() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        return userDetails.getUser().getId();
    }
    
    private void verifyRecruiterOwnership(Long recruiterId) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"))) {
            return;
        }

        Long loggedInUserId = getLoggedInUserId();

        Recruiter recruiter = recruiterRepo.findById(recruiterId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Recruiter not found"));

        if (!recruiter.getUser().getId().equals(loggedInUserId)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You are not authorized to access this recruiter profile");
        }
    }
    private void verifyAdminAccess() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Only ADMIN can perform this operation");
        }
    }
}