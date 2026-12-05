
package com.smarthire.service;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.core.io.Resource;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.smarthire.dto.request.CandidateRequestDto;
import com.smarthire.dto.request.CandidateUpdateRequestDto;
import com.smarthire.dto.response.CandidateDashboardResponseDto;
import com.smarthire.dto.response.CandidateResponseDto;
import com.smarthire.entity.ApplicationStatus;
import com.smarthire.entity.Candidate;
import com.smarthire.entity.Role;
import com.smarthire.entity.User;
import com.smarthire.exception.DuplicateResourceException;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.repository.ApplicationRepository;
import com.smarthire.repository.CandidateRepository;
import com.smarthire.repository.UserRepository;
import com.smarthire.security.CustomUserDetails;

@Service
public class CandidateService {

    private final CandidateRepository candidateRepo;
    private final UserRepository userRepo;
    private final ApplicationRepository applicationRepo;
    private final ResumeStorageService resumeStorageService;

    public CandidateService(
            CandidateRepository candidateRepo,
            UserRepository userRepo,
            ApplicationRepository applicationRepo,
            ResumeStorageService resumeStorageService) {

        this.candidateRepo = candidateRepo;
        this.userRepo = userRepo;
        this.applicationRepo = applicationRepo;
        this.resumeStorageService = resumeStorageService;
    }

    // 1. Get all candidates
    public List<CandidateResponseDto> getAllCandidates() {

        return candidateRepo.findAll()
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    // 2. Get candidate by ID
    public Optional<CandidateResponseDto> getCandidateById(Long id) {
    	
    	verifyCandidateOwnership(id);

        return candidateRepo.findById(id)
                .map(this::convertToDto);
    }

    // 3. Get candidate by User ID
    public Optional<CandidateResponseDto> getCandidateByUserId(Long userId) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        boolean isCandidate = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_CANDIDATE"));

        if (isCandidate && !getLoggedInUserId().equals(userId)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You are not authorized to access this candidate profile");
        }

        if (!isAdmin && !isCandidate) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You are not authorized to access this candidate profile");
        }

        return candidateRepo.findByUserId(userId)
                .map(this::convertToDto);
    }

    // 4. Create candidate
    public CandidateResponseDto createCandidate(CandidateRequestDto request) {

        if (request == null || request.getUserId() == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        if (request.getExperience() != null && request.getExperience() < 0) {
            throw new IllegalArgumentException(
                    "Experience cannot be negative");
        }

        User user = userRepo.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getRole() != Role.CANDIDATE) {
            throw new IllegalArgumentException(
                    "User must have CANDIDATE role");
        }
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin && !user.getId().equals(getLoggedInUserId())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You are not authorized to create a profile for this user");
        }

        if (candidateRepo.findByUserId(user.getId()).isPresent()) {
            throw new DuplicateResourceException(
                    "Candidate profile already exists for this user");
        }

        Candidate candidate = new Candidate();

        candidate.setUser(user);
        candidate.setResumeUrl(request.getResumeUrl());
        candidate.setSkills(request.getSkills());
        candidate.setExperience(request.getExperience());

        Candidate savedCandidate = candidateRepo.save(candidate);

        return convertToDto(savedCandidate);
    }

    // 5. Update candidate
    @Transactional
    public CandidateResponseDto updateCandidate(
            Long id, CandidateUpdateRequestDto request) {
    	verifyCandidateOwnership(id);

        if (request == null) {
            throw new IllegalArgumentException(
                    "Update details are required");
        }

        if (request.getExperience() != null && request.getExperience() < 0) {
            throw new IllegalArgumentException(
                    "Experience cannot be negative");
        }

        Candidate existingCandidate = candidateRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate not found"));

        if (request.getFullname() != null) {
            existingCandidate.getUser()
                    .setFullname(request.getFullname());

            userRepo.save(existingCandidate.getUser());
        }

        if (request.getResumeUrl() != null) {
            existingCandidate.setResumeUrl(request.getResumeUrl());
        }

        if (request.getSkills() != null) {
            existingCandidate.setSkills(request.getSkills());
        }

        if (request.getExperience() != null) {
            existingCandidate.setExperience(request.getExperience());
        }

        Candidate updatedCandidate = candidateRepo.save(existingCandidate);

        return convertToDto(updatedCandidate);
    }

    // 6. Delete candidate
    public void deleteCandidate(Long id) {
    	

        Candidate existingCandidate = candidateRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate not found"));

        candidateRepo.delete(existingCandidate);
    }

    // 7. Convert Entity to Response DTO
    private CandidateResponseDto convertToDto(Candidate candidate) {

        return new CandidateResponseDto(
                candidate.getId(),
                candidate.getUser().getId(),
                candidate.getUser().getFullname(),
                candidate.getUser().getEmail(),
                candidate.getResumeUrl(),
                candidate.getSkills(),
                candidate.getExperience()
        );
    }
    
 // Candidate Dashboard
    public CandidateDashboardResponseDto getCandidateDashboard() {

        Long userId = getLoggedInUserId();

        // Verify that the logged-in user has a candidate profile
        candidateRepo.findByUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Candidate profile not found"));

        long totalApplications =
                applicationRepo.countByCandidate_User_Id(userId);

        long applicationsUnderReview =
                applicationRepo.countByCandidate_User_IdAndStatus(
                        userId, ApplicationStatus.UNDER_REVIEW);

        long shortlistedApplications =
                applicationRepo.countByCandidate_User_IdAndStatus(
                        userId, ApplicationStatus.SHORTLISTED);

        long rejectedApplications =
                applicationRepo.countByCandidate_User_IdAndStatus(
                        userId, ApplicationStatus.REJECTED);

        long hiredApplications =
                applicationRepo.countByCandidate_User_IdAndStatus(
                        userId, ApplicationStatus.HIRED);

        return new CandidateDashboardResponseDto(
                totalApplications,
                applicationsUnderReview,
                shortlistedApplications,
                rejectedApplications,
                hiredApplications);
    }
    
    
    @Transactional
    public String uploadResume(MultipartFile file) throws IOException {

        Long userId = getLoggedInUserId();

        Candidate candidate = candidateRepo.findByUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Candidate profile not found"));

        String filename = resumeStorageService.storeFile(file);

        candidate.setResumeUrl(filename);

        candidateRepo.save(candidate);

        return filename;
    }
    
    public Resource downloadResume() {

        Long userId = getLoggedInUserId();

        Candidate candidate = candidateRepo.findByUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Candidate profile not found"));

        String filename = candidate.getResumeUrl();

        if (filename == null || filename.isBlank()) {
            throw new ResourceNotFoundException("No resume uploaded yet");
        }

        return resumeStorageService.loadFileAsResource(filename);
    }
    
    @Transactional
    public String replaceResume(MultipartFile file) throws IOException {

        Long userId = getLoggedInUserId();

        Candidate candidate = candidateRepo.findByUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Candidate profile not found"));

        String oldFilename = candidate.getResumeUrl();

        // Store the new resume first
        String newFilename = resumeStorageService.storeFile(file);

        // Update database with new filename
        candidate.setResumeUrl(newFilename);
        candidateRepo.save(candidate);

        // Delete old resume after successful database update
        if (oldFilename != null && !oldFilename.isBlank()) {
            resumeStorageService.deleteFile(oldFilename);
        }

        return newFilename;
    }
    @Transactional
    public void deleteResume() throws IOException {

        Long userId = getLoggedInUserId();

        Candidate candidate = candidateRepo.findByUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Candidate profile not found"));

        String filename = candidate.getResumeUrl();

        if (filename == null || filename.isBlank()) {
            throw new ResourceNotFoundException("No resume uploaded yet");
        }

        resumeStorageService.deleteFile(filename);

        candidate.setResumeUrl(null);

        candidateRepo.save(candidate);
    }
    private Long getLoggedInUserId() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        return userDetails.getUser().getId();
    }
    private void verifyCandidateOwnership(Long candidateId) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        boolean canViewAnyCandidate = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                        || authority.getAuthority().equals("ROLE_RECRUITER"));

        if (canViewAnyCandidate) {
            return;
        }

        Long loggedInUserId = getLoggedInUserId();

        Candidate candidate = candidateRepo.findById(candidateId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Candidate not found"));

        if (!candidate.getUser().getId().equals(loggedInUserId)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You are not authorized to access this candidate profile");
        }
    }
}
