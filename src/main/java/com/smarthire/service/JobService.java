package com.smarthire.service;

import java.math.BigDecimal;
import com.smarthire.entity.JobType;
import com.smarthire.specification.JobSpecification;
import java.time.LocalDate;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.smarthire.security.CustomUserDetails;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.smarthire.dto.request.JobRequestDto;
import com.smarthire.dto.response.JobResponseDto;
import com.smarthire.entity.Company;
import com.smarthire.entity.Job;
import com.smarthire.entity.JobStatus;
import com.smarthire.entity.Recruiter;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.repository.CompanyRepository;
import com.smarthire.repository.JobRepository;
import com.smarthire.repository.RecruiterRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@Service
public class JobService {
	    private final JobRepository jobRepo;
	    private final CompanyRepository companyRepo;
	    private final RecruiterRepository recruiterRepo;
	    private static final Logger logger =
	            LoggerFactory.getLogger(JobService.class);
	    
	    
	    public JobService(JobRepository jobRepo, CompanyRepository companyRepo, RecruiterRepository recruiterRepo) {
			super();
			this.jobRepo = jobRepo;
			this.companyRepo = companyRepo;
			this.recruiterRepo = recruiterRepo;
		}
			
			
			public List<JobResponseDto> getAllJobs() {
			
			    return jobRepo.findAll()
			            .stream()
			            .map(this::convertToDto)
			            .collect(Collectors.toList());
			}
			
			public Page<JobResponseDto> getAllJobs(Pageable pageable) {

			    return jobRepo.findAll(pageable)
			            .map(this::convertToDto);
			}


			public Optional<JobResponseDto> getJobById(Long id) {
			
			    return jobRepo.findById(id)
			            .map(this::convertToDto);
			}

	    
			public List<JobResponseDto> getJobsByTitle(String title) {

			    return jobRepo.findByTitleContainingIgnoreCase(title)
			            .stream()
			            .map(this::convertToDto)
			            .collect(Collectors.toList());
			}

			// Search jobs by location (partial and case-insensitive)
			public List<JobResponseDto> getJobsByLocation(String location) {

			    return jobRepo.findByLocationContainingIgnoreCase(location)
			            .stream()
			            .map(this::convertToDto)
			            .collect(Collectors.toList());
			}
			
			public List<JobResponseDto> filterJobs(
			        String location,
			        BigDecimal minSalary,
			        BigDecimal maxSalary,
			        Integer minExperience,
			        Integer maxExperience,
			        JobType jobType,
			        Long companyId) {
				if (minSalary != null && maxSalary != null
				        && minSalary.compareTo(maxSalary) > 0) {

				    throw new IllegalArgumentException(
				            "Minimum salary cannot be greater than maximum salary");
				}
				if (minExperience != null && maxExperience != null
				        && minExperience > maxExperience) {

				    throw new IllegalArgumentException(
				            "Minimum experience cannot be greater than maximum experience");
				}

			    return jobRepo.findAll(
			            JobSpecification.filterJobs(
			                    location,
			                    minSalary,
			                    maxSalary,
			                    minExperience,
			                    maxExperience,
			                    jobType,
			                    companyId
			            )
			    ).stream()
			     .map(this::convertToDto)
			     .collect(Collectors.toList());
			}
	    

			public JobResponseDto createJob(JobRequestDto request) {
			
			    if (request == null) {
			        throw new IllegalArgumentException("Job cannot be null");
			    }
			
			    Company company = companyRepo.findById(request.getCompanyId())
			            .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
			
			    Recruiter recruiter = recruiterRepo.findById(request.getRecruiterId())
			            .orElseThrow(() -> new ResourceNotFoundException("Recruiter not found"));
			    Authentication authentication =
			            SecurityContextHolder.getContext().getAuthentication();

			    boolean isAdmin = authentication.getAuthorities().stream()
			            .anyMatch(authority ->
			                    authority.getAuthority().equals("ROLE_ADMIN"));

			    if (!isAdmin && !recruiter.getUser().getId().equals(getLoggedInUserId())) {
			        throw new org.springframework.security.access.AccessDeniedException(
			                "You can create jobs only under your own recruiter profile");
			    }
			    if (!isAdmin && !recruiter.getCompany().getId()
			            .equals(company.getId())) {

			        throw new org.springframework.security.access.AccessDeniedException(
			                "You can create jobs only for your associated company");
			    }
			
			    Job job = new Job();
			
			    job.setTitle(request.getTitle());
			    job.setDescription(request.getDescription());
			    job.setLocation(request.getLocation());
			    job.setSalary(request.getSalary());
			    job.setCompany(company);
			    job.setExperienceRequired(request.getExperienceRequired());
			    job.setJobType(request.getJobType());
			    job.setRecruiter(recruiter);
			    job.setExpiryDate(request.getExpiryDate());
			    job.setStatus(JobStatus.OPEN);
			    Job savedJob = jobRepo.save(job);
			    logger.info("Job created successfully. Job ID: {}, Recruiter ID: {}",
			            savedJob.getId(), recruiter.getId());
			    return convertToDto(savedJob);
			}

	    
			public JobResponseDto updateJob(Long id, JobRequestDto request) {
				
				
				verifyJobOwnership(id);
				if (request == null) {
				    throw new IllegalArgumentException("Job request cannot be null");
				}

			    Job existingJob = jobRepo.findById(id)
			            .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

			    existingJob.setTitle(request.getTitle());
			    existingJob.setDescription(request.getDescription());
			    existingJob.setLocation(request.getLocation());
			    existingJob.setSalary(request.getSalary());
			    existingJob.setExperienceRequired(request.getExperienceRequired());
			    existingJob.setJobType(request.getJobType());
			    if (existingJob.getStatus() == JobStatus.CLOSED) {
			        throw new IllegalArgumentException(
			                "Closed jobs cannot be updated");
			    }

			    if (request.getExpiryDate().isBefore(LocalDate.now())) {
			        throw new IllegalArgumentException(
			                "Expiry date cannot be in the past");
			    }

			    existingJob.setExpiryDate(request.getExpiryDate());
			    
			    Job updatedJob = jobRepo.save(existingJob);
			    logger.info("Job updated successfully. Job ID: {}",
			            updatedJob.getId());
			    return convertToDto(updatedJob);
			}
			
			public JobResponseDto closeJob(Long id) {

			    // Verify that the logged-in recruiter owns this job.
			    verifyJobOwnership(id);

			    Job job = jobRepo.findById(id)
			            .orElseThrow(() ->
			                    new ResourceNotFoundException("Job not found"));

			    if (job.getStatus() == JobStatus.CLOSED) {
			        throw new IllegalArgumentException(
			                "Job is already closed");
			    }

			    job.setStatus(JobStatus.CLOSED);

			    Job closedJob = jobRepo.save(job);

			    logger.info("Job closed successfully. Job ID: {}", id);

			    return convertToDto(closedJob);
			}
	    
	    public void deleteJob(Long id) {
	    	verifyJobOwnership(id);
	        Job existingJob = jobRepo.findById(id)
	                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

	        jobRepo.delete(existingJob);
	        logger.info("Job deleted successfully. Job ID: {}", id);
	    }
	    
	    private JobResponseDto convertToDto(Job job) {
	        JobResponseDto dto = new JobResponseDto();

	        dto.setId(job.getId());
	        dto.setTitle(job.getTitle());
	        dto.setDescription(job.getDescription());
	        dto.setLocation(job.getLocation());
	        dto.setSalary(job.getSalary());
	        dto.setExperienceRequired(job.getExperienceRequired());
	        dto.setJobType(job.getJobType());
	        dto.setCompanyId(job.getCompany().getId());
	        dto.setRecruiterId(job.getRecruiter().getId());
	        
	        dto.setStatus(job.getStatus());
	        dto.setExpiryDate(job.getExpiryDate());

	        return dto;
	    }
	    
	    private Long getLoggedInUserId() {

	        Authentication authentication =
	                SecurityContextHolder.getContext().getAuthentication();

	        CustomUserDetails userDetails =
	                (CustomUserDetails) authentication.getPrincipal();

	        return userDetails.getUser().getId();
	    }
	    private void verifyJobOwnership(Long jobId) {

	        Authentication authentication =
	                SecurityContextHolder.getContext().getAuthentication();

	        boolean isAdmin = authentication.getAuthorities().stream()
	                .anyMatch(authority ->
	                        authority.getAuthority().equals("ROLE_ADMIN"));

	        if (isAdmin) {
	            return;
	        }

	        Long loggedInUserId = getLoggedInUserId();

	        Job job = jobRepo.findById(jobId)
	                .orElseThrow(() ->
	                        new ResourceNotFoundException("Job not found"));

	        if (!job.getRecruiter().getUser().getId().equals(loggedInUserId)) {
	            throw new org.springframework.security.access.AccessDeniedException(
	                    "You are not authorized to access this job");
	        }
	    }
}
