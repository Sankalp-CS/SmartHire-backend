
package com.smarthire.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smarthire.dto.request.SavedJobRequestDto;
import com.smarthire.dto.response.SavedJobResponseDto;
import com.smarthire.entity.Candidate;
import com.smarthire.entity.Job;
import com.smarthire.entity.SavedJob;
import com.smarthire.exception.DuplicateResourceException;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.repository.CandidateRepository;
import com.smarthire.repository.JobRepository;
import com.smarthire.repository.SavedJobRepository;
import com.smarthire.security.CustomUserDetails;

@Service
public class SavedJobService {

    private final SavedJobRepository savedJobRepo;
    private final CandidateRepository candidateRepo;
    private final JobRepository jobRepo;

    private static final Logger logger =
            LoggerFactory.getLogger(SavedJobService.class);

    public SavedJobService(
            SavedJobRepository savedJobRepo,
            CandidateRepository candidateRepo,
            JobRepository jobRepo) {

        this.savedJobRepo = savedJobRepo;
        this.candidateRepo = candidateRepo;
        this.jobRepo = jobRepo;
    }

    // 1. Save a job
    @Transactional
    public SavedJobResponseDto saveJob(SavedJobRequestDto request) {

        if (request == null
                || request.getCandidateId() == null
                || request.getJobId() == null) {

            throw new IllegalArgumentException(
                    "Candidate ID and Job ID are required");
        }

        Candidate candidate = candidateRepo.findById(
                request.getCandidateId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Candidate not found"));

        verifyCandidateOwnership(candidate);

        Job job = jobRepo.findById(request.getJobId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Job not found"));

        if (savedJobRepo.existsByCandidate_IdAndJob_Id(
                candidate.getId(), job.getId())) {

            throw new DuplicateResourceException(
                    "Job is already saved by this candidate");
        }

        SavedJob savedJob = new SavedJob();

        savedJob.setCandidate(candidate);
        savedJob.setJob(job);

        SavedJob saved = savedJobRepo.save(savedJob);

        logger.info(
                "Job bookmarked. Candidate ID: {}, Job ID: {}",
                candidate.getId(),
                job.getId());

        return convertToDto(saved);
    }

    // 2. Get saved jobs by candidate ID
    @Transactional(readOnly = true)
    public List<SavedJobResponseDto> getSavedJobs(
            Long candidateId) {

        Candidate candidate = candidateRepo.findById(candidateId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Candidate not found"));

        verifyCandidateOwnership(candidate);

        return savedJobRepo
                .findAllByCandidate_IdOrderBySavedAtDesc(candidateId)
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    // 3. Remove a saved job
    @Transactional
    public void removeSavedJob(Long savedJobId) {

        SavedJob savedJob = savedJobRepo.findById(savedJobId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Saved job not found"));

        verifyCandidateOwnership(savedJob.getCandidate());

        savedJobRepo.delete(savedJob);

        logger.info(
                "Saved job removed. Saved Job ID: {}",
                savedJobId);
    }

    // 4. Verify candidate ownership
    private void verifyCandidateOwnership(Candidate candidate) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        boolean isCandidate = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority()
                                .equals("ROLE_CANDIDATE"));

        if (!isCandidate) {
            throw new AccessDeniedException(
                    "Only candidates can manage saved jobs");
        }

        Long loggedInUserId = getLoggedInUserId();

        if (!candidate.getUser().getId().equals(loggedInUserId)) {
            throw new AccessDeniedException(
                    "You can manage only your own saved jobs");
        }
    }

    // 5. Convert Entity into DTO
    private SavedJobResponseDto convertToDto(SavedJob savedJob) {

        SavedJobResponseDto dto =
                new SavedJobResponseDto();

        dto.setId(savedJob.getId());

        dto.setCandidateId(
                savedJob.getCandidate().getId());

        dto.setJobId(
                savedJob.getJob().getId());

        dto.setJobTitle(
                savedJob.getJob().getTitle());

        dto.setLocation(
                savedJob.getJob().getLocation());

        dto.setSavedAt(
                savedJob.getSavedAt());

        return dto;
    }

    // 6. Get logged-in user ID
    private Long getLoggedInUserId() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        return userDetails.getUser().getId();
    }
}
