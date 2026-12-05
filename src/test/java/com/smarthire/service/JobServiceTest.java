package com.smarthire.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import com.smarthire.dto.request.JobRequestDto;
import com.smarthire.dto.response.JobResponseDto;
import com.smarthire.entity.Company;
import com.smarthire.entity.Job;
import com.smarthire.entity.JobStatus;
import com.smarthire.entity.JobType;
import com.smarthire.entity.Recruiter;
import com.smarthire.entity.User;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.repository.CompanyRepository;
import com.smarthire.repository.JobRepository;
import com.smarthire.repository.RecruiterRepository;
import com.smarthire.security.CustomUserDetails;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @Mock
    private JobRepository jobRepo;

    @Mock
    private CompanyRepository companyRepo;

    @Mock
    private RecruiterRepository recruiterRepo;

    @Mock
    private Authentication authentication;

    @Mock
    private CustomUserDetails userDetails;

    @Mock
    private User loggedInUser;

    @InjectMocks
    private JobService jobService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private void authenticateAsAdmin() {
        SecurityContext context = SecurityContextHolder.createEmptyContext();

        doReturn(Set.of(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .when(authentication).getAuthorities();

        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
    }

    private Job mockJob() {
        Job job = mock(Job.class);
        Company company = mock(Company.class);
        Recruiter recruiter = mock(Recruiter.class);

        doReturn(10L).when(job).getId();
        doReturn("Java Developer").when(job).getTitle();
        doReturn("Backend development").when(job).getDescription();
        doReturn("Indore").when(job).getLocation();
        doReturn(new BigDecimal("500000")).when(job).getSalary();
        doReturn(2).when(job).getExperienceRequired();
        doReturn(JobType.FULL_TIME).when(job).getJobType();
        doReturn(company).when(job).getCompany();
        doReturn(recruiter).when(job).getRecruiter();
        doReturn(20L).when(company).getId();
        doReturn(30L).when(recruiter).getId();
        doReturn(JobStatus.OPEN).when(job).getStatus();
        doReturn(LocalDate.now().plusDays(30)).when(job).getExpiryDate();

        return job;
    }

    private JobRequestDto validRequest() {
        JobRequestDto request = new JobRequestDto();
        request.setTitle("Java Developer");
        request.setDescription("Backend development");
        request.setLocation("Indore");
        request.setSalary(new BigDecimal("500000"));
        request.setExperienceRequired(2);
        request.setJobType(JobType.FULL_TIME);
        request.setCompanyId(20L);
        request.setRecruiterId(30L);
        request.setExpiryDate(LocalDate.now().plusDays(30));
        return request;
    }

    @Test
    void getAllJobs_shouldReturnAllJobs() {
        doReturn(List.of(mockJob())).when(jobRepo).findAll();

        List<JobResponseDto> result = jobService.getAllJobs();

        assertEquals(1, result.size());
        assertEquals("Java Developer", result.get(0).getTitle());
    }

    @Test
    void getAllJobs_shouldReturnPagedResults() {
        Pageable pageable = PageRequest.of(0, 5);
        Page<Job> jobPage = new PageImpl<>(List.of(mockJob()));

        doReturn(jobPage).when(jobRepo).findAll(pageable);

        Page<JobResponseDto> result = jobService.getAllJobs(pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("Java Developer", result.getContent().get(0).getTitle());
    }

    @Test
    void getJobById_shouldReturnJob_whenJobExists() {
        doReturn(Optional.of(mockJob())).when(jobRepo).findById(10L);

        Optional<JobResponseDto> result = jobService.getJobById(10L);

        assertTrue(result.isPresent());
        assertEquals("Java Developer", result.get().getTitle());
    }

    @Test
    void getJobById_shouldReturnEmpty_whenJobDoesNotExist() {
        doReturn(Optional.empty()).when(jobRepo).findById(99L);

        Optional<JobResponseDto> result = jobService.getJobById(99L);

        assertTrue(result.isEmpty());
    }

    @Test
    void getJobsByTitle_shouldReturnMatchingJobs() {
        doReturn(List.of(mockJob()))
                .when(jobRepo).findByTitleContainingIgnoreCase("java");

        List<JobResponseDto> result = jobService.getJobsByTitle("java");

        assertEquals(1, result.size());
    }

    @Test
    void getJobsByLocation_shouldReturnMatchingJobs() {
        doReturn(List.of(mockJob()))
                .when(jobRepo).findByLocationContainingIgnoreCase("indore");

        List<JobResponseDto> result = jobService.getJobsByLocation("indore");

        assertEquals(1, result.size());
    }

    @Test
    void filterJobs_shouldRejectMinimumSalaryGreaterThanMaximum() {
        assertThrows(IllegalArgumentException.class,
                () -> jobService.filterJobs(
                        null, new BigDecimal("900000"),
                        new BigDecimal("500000"), null, null, null, null));

        verifyNoInteractions(jobRepo);
    }

    @Test
    void filterJobs_shouldRejectMinimumExperienceGreaterThanMaximum() {
        assertThrows(IllegalArgumentException.class,
                () -> jobService.filterJobs(
                        null, null, null, 5, 2, null, null));

        verifyNoInteractions(jobRepo);
    }

    @Test
    void filterJobs_shouldReturnResultsForValidFilters() {
        doReturn(List.of(mockJob()))
                .when(jobRepo).findAll(any(Specification.class));

        List<JobResponseDto> result = jobService.filterJobs(
                "Indore",
                new BigDecimal("300000"),
                new BigDecimal("800000"),
                1,
                4,
                JobType.FULL_TIME,
                20L);

        assertEquals(1, result.size());
    }

    @Test
    void createJob_shouldRejectNullRequest() {
        assertThrows(IllegalArgumentException.class,
                () -> jobService.createJob(null));

        verifyNoInteractions(companyRepo, recruiterRepo, jobRepo);
    }

    @Test
    void createJob_shouldThrowWhenCompanyDoesNotExist() {
        doReturn(Optional.empty()).when(companyRepo).findById(20L);

        assertThrows(ResourceNotFoundException.class,
                () -> jobService.createJob(validRequest()));

        verifyNoInteractions(recruiterRepo, jobRepo);
    }

    @Test
    void createJob_shouldCreateJob_whenAdminCreatesIt() {
        authenticateAsAdmin();

        JobRequestDto request = validRequest();
        Company company = mock(Company.class);
        Recruiter recruiter = mock(Recruiter.class);
        Job savedJob = mockJob();

        doReturn(Optional.of(company)).when(companyRepo).findById(20L);
        doReturn(Optional.of(recruiter)).when(recruiterRepo).findById(30L);
        doReturn(savedJob).when(jobRepo).save(any(Job.class));

        JobResponseDto result = jobService.createJob(request);

        assertNotNull(result);
        assertEquals("Java Developer", result.getTitle());
        verify(jobRepo).save(any(Job.class));
    }

    @Test
    void updateJob_shouldRejectNullRequest() {
        authenticateAsAdmin();

        assertThrows(IllegalArgumentException.class,
                () -> jobService.updateJob(10L, null));

        verify(jobRepo, never()).save(any(Job.class));
    }

    @Test
    void updateJob_shouldThrowWhenJobDoesNotExist() {
        authenticateAsAdmin();
        doReturn(Optional.empty()).when(jobRepo).findById(10L);

        assertThrows(ResourceNotFoundException.class,
                () -> jobService.updateJob(10L, validRequest()));
    }

    @Test
    void updateJob_shouldRejectClosedJob() {
        authenticateAsAdmin();

        Job closedJob = mock(Job.class);
        doReturn(JobStatus.CLOSED).when(closedJob).getStatus();
        doReturn(Optional.of(closedJob)).when(jobRepo).findById(10L);

        assertThrows(IllegalArgumentException.class,
                () -> jobService.updateJob(10L, validRequest()));

        verify(jobRepo, never()).save(any(Job.class));
    }

    @Test
    void updateJob_shouldRejectExpiryDateInPast() {
        authenticateAsAdmin();

        Job openJob = mock(Job.class);
        doReturn(JobStatus.OPEN).when(openJob).getStatus();
        doReturn(Optional.of(openJob)).when(jobRepo).findById(10L);

        JobRequestDto request = validRequest();
        request.setExpiryDate(LocalDate.now().minusDays(1));

        assertThrows(IllegalArgumentException.class,
                () -> jobService.updateJob(10L, request));

        verify(jobRepo, never()).save(any(Job.class));
    }

    @Test
    void closeJob_shouldRejectAlreadyClosedJob() {
        authenticateAsAdmin();

        Job closedJob = mock(Job.class);
        doReturn(JobStatus.CLOSED).when(closedJob).getStatus();
        doReturn(Optional.of(closedJob)).when(jobRepo).findById(10L);

        assertThrows(IllegalArgumentException.class,
                () -> jobService.closeJob(10L));

        verify(jobRepo, never()).save(any(Job.class));
    }

    @Test
    void closeJob_shouldCloseOpenJob() {
        authenticateAsAdmin();

        Job openJob = mockJob();
        doReturn(Optional.of(openJob)).when(jobRepo).findById(10L);
        doReturn(openJob).when(jobRepo).save(openJob);

        JobResponseDto result = jobService.closeJob(10L);

        assertNotNull(result);
        verify(openJob).setStatus(JobStatus.CLOSED);
        verify(jobRepo).save(openJob);
    }

    
    @Test
    void deleteJob_shouldDeleteJob_whenAdminDeletesIt() {

        authenticateAsAdmin();

        Job job = mock(Job.class);

        doReturn(Optional.of(job)).when(jobRepo).findById(10L);

        jobService.deleteJob(10L);

        verify(jobRepo).delete(job);
    }

    @Test
    void deleteJob_shouldThrowWhenJobDoesNotExist() {
        authenticateAsAdmin();
        doReturn(Optional.empty()).when(jobRepo).findById(10L);

        assertThrows(ResourceNotFoundException.class,
                () -> jobService.deleteJob(10L));

        verify(jobRepo, never()).delete(any(Job.class));
    }

    @Test
    void deleteJob_shouldRejectRecruiterWhoDoesNotOwnJob() {
        SecurityContext context = SecurityContextHolder.createEmptyContext();

        doReturn(Set.of(new SimpleGrantedAuthority("ROLE_RECRUITER")))
                .when(authentication).getAuthorities();
        doReturn(userDetails).when(authentication).getPrincipal();
        doReturn(loggedInUser).when(userDetails).getUser();
        doReturn(100L).when(loggedInUser).getId();

        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        Job job = mock(Job.class);
        Recruiter recruiter = mock(Recruiter.class);
        User jobOwner = mock(User.class);

        doReturn(recruiter).when(job).getRecruiter();
        doReturn(jobOwner).when(recruiter).getUser();
        doReturn(200L).when(jobOwner).getId();
        doReturn(Optional.of(job)).when(jobRepo).findById(10L);

        assertThrows(AccessDeniedException.class,
                () -> jobService.deleteJob(10L));

        verify(jobRepo, never()).delete(any(Job.class));
    }
}