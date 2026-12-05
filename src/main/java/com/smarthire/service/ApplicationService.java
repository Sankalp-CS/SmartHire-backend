
package com.smarthire.service;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;

import com.smarthire.security.CustomUserDetails;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smarthire.dto.response.ApplicationResponseDto;
import com.smarthire.dto.request.ApplicationRequestDto;
import com.smarthire.dto.request.ApplicationUpdateRequestDto;
import com.smarthire.entity.Application;
import com.smarthire.entity.ApplicationStatus;
import com.smarthire.entity.Candidate;
import com.smarthire.entity.Job;
import com.smarthire.entity.JobStatus;
import com.smarthire.exception.DuplicateResourceException;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.repository.ApplicationRepository;
import com.smarthire.repository.CandidateRepository;
import com.smarthire.repository.JobRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepo;
    private final CandidateRepository candidateRepo;
    private final JobRepository jobRepo;
    private static final Logger logger =
    LoggerFactory.getLogger(ApplicationService.class);
    private final EmailService emailService;

    public ApplicationService(
            ApplicationRepository applicationRepo,
            CandidateRepository candidateRepo,
            JobRepository jobRepo,
            EmailService emailService) {

        this.applicationRepo = applicationRepo;
        this.candidateRepo = candidateRepo;
        this.jobRepo = jobRepo;
        this.emailService = emailService;
    }

    // 1. Retrieve all applications
    public List<ApplicationResponseDto> getAllApplications() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        boolean isRecruiter = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_RECRUITER"));

        List<Application> applications;

        if (isAdmin) {

            applications = applicationRepo.findAll();

        } else if (isRecruiter) {

            Long loggedInUserId = getLoggedInUserId();

            applications =
                    applicationRepo.findByJob_Recruiter_User_Id(loggedInUserId);

        } else {

            throw new AccessDeniedException(
                    "You are not authorized to view all applications");
        }

        return applications.stream()
                .map(this::convertToDto)
                .toList();
    }

    // 2. Retrieve application by ID
    public Optional<ApplicationResponseDto> getApplicationById(Long id) {
    	verifyApplicationOwnership(id);
        return applicationRepo.findById(id)
                .map(this::convertToDto);
    }

    // 3. Retrieve applications by candidate
    public List<ApplicationResponseDto> getApplicationsByCandidateId(
            Long candidateId) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin) {

            Long loggedInUserId = getLoggedInUserId();

            Candidate candidate = candidateRepo.findById(candidateId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Candidate not found"));

            if (!candidate.getUser().getId().equals(loggedInUserId)) {
                throw new AccessDeniedException(
                        "You can view only your own applications");
            }
        }

        return applicationRepo.findByCandidateId(candidateId)
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    // 4. Retrieve applications by job
    public List<ApplicationResponseDto> getApplicationsByJobId(Long jobId) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin) {

            Long loggedInUserId = getLoggedInUserId();

            Job job = jobRepo.findById(jobId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Job not found"));

            if (!job.getRecruiter().getUser().getId().equals(loggedInUserId)) {
                throw new AccessDeniedException(
                        "You can view applications only for your own jobs");
            }
        }

        return applicationRepo.findByJobId(jobId)
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    // 5. Apply for a job
    public ApplicationResponseDto applyForJob(
            ApplicationRequestDto request) {

        if (request == null
                || request.getCandidateId() == null
                || request.getJobId() == null) {

            throw new IllegalArgumentException(
                    "Candidate ID and Job ID are required");
        }

        Long candidateId = request.getCandidateId();
        Long jobId = request.getJobId();
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin && !candidateRepo.findById(candidateId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Candidate not found"))
                .getUser().getId().equals(getLoggedInUserId())) {

            throw new AccessDeniedException(
                    "You can apply only using your own candidate profile");
        }

//        if (applicationRepo.existsByCandidateIdAndJobId(
//                candidateId, jobId)) {
//
//            throw new DuplicateResourceException(
//                    "Candidate has already applied for this job");
//        }

        Candidate candidate = candidateRepo.findById(candidateId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Candidate not found"));

        Job job = jobRepo.findById(jobId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Job not found"));
        
     // Check whether the job is open.
        if (job.getStatus() != JobStatus.OPEN) {
            throw new IllegalArgumentException(
                    "This job is closed and not accepting applications");
        }

        // Check whether the job has expired.
        if (job.getExpiryDate() != null
                && LocalDate.now().isAfter(job.getExpiryDate())) {

            throw new IllegalArgumentException(
                    "This job has expired and is not accepting applications");
        }

        Application application = new Application();

        application.setCandidate(candidate);
        application.setJob(job);
        application.setStatus(ApplicationStatus.APPLIED);

        // Use the candidate's saved resume if none is supplied.
        String resumeUrl = request.getResumeUrl();

        if (resumeUrl == null || resumeUrl.isBlank()) {
            resumeUrl = candidate.getResumeUrl();
        }

        application.setResumeUrl(resumeUrl);

        Application savedApplication =
                applicationRepo.save(application);
        try {
            emailService.sendApplicationSubmittedEmail(
                    job.getRecruiter().getUser().getEmail(),
                    candidate.getUser().getFullname(),
                    job.getTitle(),
                    savedApplication.getId()
            );

            logger.info("Application notification email sent to recruiter");

        } catch (Exception e) {
            logger.error("Failed to send application notification email", e);
        }
        
        logger.info("Application submitted. Application ID: {}, Candidate ID: {}, Job ID: {}",
                savedApplication.getId(),
                candidate.getId(),
                job.getId());
        return convertToDto(savedApplication);
    }

    // 6. Update application status and recruiter feedback
    

@Transactional
public ApplicationResponseDto updateApplication(
        Long applicationId,
        ApplicationUpdateRequestDto request) {

    verifyApplicationOwnership(applicationId);

    Authentication authentication =
            SecurityContextHolder.getContext().getAuthentication();

    boolean isCandidate = authentication.getAuthorities().stream()
            .anyMatch(authority ->
                    authority.getAuthority().equals("ROLE_CANDIDATE"));

    if (isCandidate) {
        throw new AccessDeniedException(
                "Candidates are not allowed to update applications");
    }

    if (request == null) {
        throw new IllegalArgumentException(
                "Update request cannot be empty");
    }

    Application existingApplication =
            applicationRepo.findById(applicationId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Application not found"));

    if (request.getStatus() != null) {

        validateStatusTransition(
                existingApplication.getStatus(),
                request.getStatus());

        existingApplication.setStatus(request.getStatus());

        try {
            emailService.sendApplicationStatusEmail(
                    existingApplication.getCandidate()
                            .getUser().getEmail(),
                    existingApplication.getCandidate()
                            .getUser().getFullname(),
                    existingApplication.getJob().getTitle(),
                    request.getStatus().name(),
                    request.getRecruiterFeedback()
            );

            logger.info("Application status notification email sent");

        } catch (Exception e) {
            logger.error("Failed to send application status notification email", e);
        }
    }

    // Recruiter feedback can be updated independently of status.
    if (request.getRecruiterFeedback() != null) {
        existingApplication.setRecruiterFeedback(
                request.getRecruiterFeedback());
    }

    logger.info("Application updated. Application ID: {}, Status: {}",
            existingApplication.getId(),
            existingApplication.getStatus());

    return convertToDto(existingApplication);
}

private void validateStatusTransition(
        ApplicationStatus currentStatus,
        ApplicationStatus newStatus) {

    boolean isValid = switch (currentStatus) {

        case APPLIED ->
                newStatus == ApplicationStatus.UNDER_REVIEW
                || newStatus == ApplicationStatus.REJECTED;

        case UNDER_REVIEW ->
                newStatus == ApplicationStatus.SHORTLISTED
                || newStatus == ApplicationStatus.REJECTED;

        case SHORTLISTED ->
                newStatus == ApplicationStatus.INTERVIEW
                || newStatus == ApplicationStatus.REJECTED;

        case INTERVIEW ->
                newStatus == ApplicationStatus.HIRED
                || newStatus == ApplicationStatus.REJECTED;

        case HIRED, REJECTED -> false;
    };

    if (!isValid) {
        throw new IllegalArgumentException(
                "Invalid application status transition from "
                + currentStatus + " to " + newStatus);
    }
}


    // 7. Delete application
    public void deleteApplication(Long applicationId) {
    	verifyApplicationOwnership(applicationId);
        Application application =
                applicationRepo.findById(applicationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Application not found"));

        applicationRepo.delete(application);
        
        logger.info("Application deleted. Application ID: {}",
                applicationId);
    }

    // Convert Entity into DTO
    private ApplicationResponseDto convertToDto(
            Application application) {

        ApplicationResponseDto dto =
                new ApplicationResponseDto();

        dto.setId(application.getId());

        dto.setCandidateId(
                application.getCandidate().getId());

        dto.setCandidateName(
                application.getCandidate().getUser().getFullname());

        dto.setCandidateEmail(
                application.getCandidate().getUser().getEmail());

        dto.setJobId(
                application.getJob().getId());

        dto.setJobTitle(
                application.getJob().getTitle());

        dto.setStatus(application.getStatus());

        dto.setAppliedAt(application.getAppliedAt());

        dto.setResumeUrl(application.getResumeUrl());

        dto.setRecruiterFeedback(
                application.getRecruiterFeedback());

        return dto;
    }
    
    private Long getLoggedInUserId() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        return userDetails.getUser().getId();
    }
    private void verifyApplicationOwnership(Long applicationId) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            return;
        }

        Application application = applicationRepo.findById(applicationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Application not found"));

        Long loggedInUserId = getLoggedInUserId();

        boolean isCandidateOwner =
                application.getCandidate().getUser().getId()
                        .equals(loggedInUserId);

        boolean isRecruiterOwner =
                application.getJob().getRecruiter().getUser().getId()
                        .equals(loggedInUserId);

        if (!isCandidateOwner && !isRecruiterOwner) {
            throw new AccessDeniedException(
                    "You are not authorized to access this application");
        }
    }
}
