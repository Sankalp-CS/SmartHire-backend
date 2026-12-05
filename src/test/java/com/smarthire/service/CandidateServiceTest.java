package com.smarthire.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.Resource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import com.smarthire.dto.request.CandidateRequestDto;
import com.smarthire.dto.request.CandidateUpdateRequestDto;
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

@ExtendWith(MockitoExtension.class)
class CandidateServiceTest {

    @Mock private CandidateRepository candidateRepo;
    @Mock private UserRepository userRepo;
    @Mock private ApplicationRepository applicationRepo;
    @Mock private ResumeStorageService resumeStorageService;

    @Mock private Authentication authentication;
    @Mock private CustomUserDetails userDetails;
    @Mock private User loggedInUser;

    @InjectMocks
    private CandidateService candidateService;

    private void authenticateAs(String role, Long userId) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();

        doReturn(Set.of(new SimpleGrantedAuthority("ROLE_" + role)))
                .when(authentication).getAuthorities();

        doReturn(userDetails).when(authentication).getPrincipal();
        doReturn(loggedInUser).when(userDetails).getUser();
        doReturn(userId).when(loggedInUser).getId();

        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
    }

    private void authenticateAsAdmin() {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        doReturn(Set.of(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .when(authentication).getAuthorities();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
    }

    private Candidate candidateWithUser(Long candidateId, Long userId) {
        Candidate candidate = mock(Candidate.class);
        User user = mock(User.class);

        doReturn(candidateId).when(candidate).getId();
        doReturn(user).when(candidate).getUser();
        doReturn(userId).when(user).getId();
        doReturn("Test Candidate").when(user).getFullname();
        doReturn("candidate@test.com").when(user).getEmail();
        doReturn("resume.pdf").when(candidate).getResumeUrl();
        doReturn("Java, Spring").when(candidate).getSkills();
        doReturn(2).when(candidate).getExperience();

        return candidate;
    }

    private CandidateRequestDto validCreateRequest() {
        CandidateRequestDto request = mock(CandidateRequestDto.class);
        doReturn(20L).when(request).getUserId();
        doReturn("resume.pdf").when(request).getResumeUrl();
        doReturn("Java, Spring").when(request).getSkills();
        doReturn(2).when(request).getExperience();
        return request;
    }

    private CandidateUpdateRequestDto emptyUpdateRequest() {
        return mock(CandidateUpdateRequestDto.class);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    // 1. Get all candidates

    @Test
    void getAllCandidates_shouldReturnCandidates() {
        Candidate candidate = candidateWithUser(1L, 20L);
        doReturn(List.of(candidate)).when(candidateRepo).findAll();

        var result = candidateService.getAllCandidates();

        assertEquals(1, result.size());
        verify(candidateRepo).findAll();
    }

    @Test
    void getAllCandidates_shouldReturnEmptyList_whenNoCandidates() {
        doReturn(List.of()).when(candidateRepo).findAll();

        var result = candidateService.getAllCandidates();

        assertTrue(result.isEmpty());
    }

    // 2. Get candidate by ID

    @Test
    void getCandidateById_shouldReturnCandidate_whenAdmin() {
        authenticateAsAdmin();
        Candidate candidate = candidateWithUser(1L, 20L);
        doReturn(Optional.of(candidate)).when(candidateRepo).findById(1L);

        var result = candidateService.getCandidateById(1L);

        assertTrue(result.isPresent());
    }

    @Test
    void getCandidateById_shouldReturnEmpty_whenCandidateDoesNotExistAndAdmin() {
        authenticateAsAdmin();
        doReturn(Optional.empty()).when(candidateRepo).findById(99L);

        var result = candidateService.getCandidateById(99L);

        assertTrue(result.isEmpty());
    }

    @Test
    void getCandidateById_shouldDenyAccess_whenDifferentCandidateOwnsProfile() {
        authenticateAs("CANDIDATE", 10L);
        Candidate candidate = mock(Candidate.class);
        User owner = mock(User.class);
        doReturn(owner).when(candidate).getUser();
        doReturn(20L).when(owner).getId();
        doReturn(Optional.of(candidate)).when(candidateRepo).findById(1L);

        assertThrows(AccessDeniedException.class,
                () -> candidateService.getCandidateById(1L));
    }

    // 3. Get candidate by User ID

    @Test
    void getCandidateByUserId_shouldReturnCandidate_whenAdmin() {
        authenticateAsAdmin();
        Candidate candidate = candidateWithUser(1L, 20L);
        doReturn(Optional.of(candidate)).when(candidateRepo).findByUserId(20L);

        var result = candidateService.getCandidateByUserId(20L);

        assertTrue(result.isPresent());
    }

    @Test
    void getCandidateByUserId_shouldReturnCandidate_whenCandidateRequestsOwnProfile() {
        authenticateAs("CANDIDATE", 20L);
        Candidate candidate = candidateWithUser(1L, 20L);
        doReturn(Optional.of(candidate)).when(candidateRepo).findByUserId(20L);

        var result = candidateService.getCandidateByUserId(20L);

        assertTrue(result.isPresent());
    }

    @Test
    void getCandidateByUserId_shouldDenyAccess_whenCandidateRequestsAnotherProfile() {
        authenticateAs("CANDIDATE", 20L);

        assertThrows(AccessDeniedException.class,
                () -> candidateService.getCandidateByUserId(30L));
    }

    @Test
    void getCandidateByUserId_shouldDenyAccess_whenRecruiterRequestsProfile() {
        authenticateAs("RECRUITER", 20L);

        assertThrows(AccessDeniedException.class,
                () -> candidateService.getCandidateByUserId(20L));
    }

    // 4. Create candidate

    @Test
    void createCandidate_shouldRejectNullRequest() {
        assertThrows(IllegalArgumentException.class,
                () -> candidateService.createCandidate(null));
    }

    @Test
    void createCandidate_shouldRejectRequestWithoutUserId() {
        CandidateRequestDto request = mock(CandidateRequestDto.class);
        doReturn(null).when(request).getUserId();

        assertThrows(IllegalArgumentException.class,
                () -> candidateService.createCandidate(request));
    }

    @Test
    void createCandidate_shouldRejectNegativeExperience() {
        CandidateRequestDto request = mock(CandidateRequestDto.class);
        doReturn(20L).when(request).getUserId();
        doReturn(-1).when(request).getExperience();

        assertThrows(IllegalArgumentException.class,
                () -> candidateService.createCandidate(request));
    }

    @Test
    void createCandidate_shouldThrow_whenUserDoesNotExist() {
        CandidateRequestDto request = validCreateRequest();
        doReturn(Optional.empty()).when(userRepo).findById(20L);

        assertThrows(ResourceNotFoundException.class,
                () -> candidateService.createCandidate(request));
    }

    @Test
    void createCandidate_shouldReject_whenUserIsNotCandidateRole() {
        CandidateRequestDto request = validCreateRequest();
        User user = mock(User.class);
        doReturn(Optional.of(user)).when(userRepo).findById(20L);
        doReturn(Role.ADMIN).when(user).getRole();

        assertThrows(IllegalArgumentException.class,
                () -> candidateService.createCandidate(request));
    }

    @Test
    void createCandidate_shouldRejectDuplicateProfile() {
        authenticateAsAdmin();
        CandidateRequestDto request = validCreateRequest();
        User user = mock(User.class);
        doReturn(20L).when(user).getId();
        doReturn(Role.CANDIDATE).when(user).getRole();
        doReturn(Optional.of(user)).when(userRepo).findById(20L);
        doReturn(Optional.of(mock(Candidate.class)))
                .when(candidateRepo).findByUserId(20L);

        assertThrows(DuplicateResourceException.class,
                () -> candidateService.createCandidate(request));
    }

    @Test
    void createCandidate_shouldCreateProfile_whenAdmin() {
        authenticateAsAdmin();
        CandidateRequestDto request = validCreateRequest();
        User user = mock(User.class);
        Candidate savedCandidate = candidateWithUser(1L, 20L);

        doReturn(20L).when(user).getId();
        doReturn(Role.CANDIDATE).when(user).getRole();
        doReturn(Optional.of(user)).when(userRepo).findById(20L);
        doReturn(Optional.empty()).when(candidateRepo).findByUserId(20L);
        doReturn(savedCandidate).when(candidateRepo).save(any(Candidate.class));

        var result = candidateService.createCandidate(request);

        assertNotNull(result);
        verify(candidateRepo).save(any(Candidate.class));
    }

    // 5. Update candidate

    @Test
    void updateCandidate_shouldRejectNullRequest() {
        authenticateAsAdmin();

        assertThrows(IllegalArgumentException.class,
                () -> candidateService.updateCandidate(1L, null));
    }

    @Test
    void updateCandidate_shouldRejectNegativeExperience() {
        authenticateAsAdmin();
        CandidateUpdateRequestDto request = mock(CandidateUpdateRequestDto.class);
        doReturn(-1).when(request).getExperience();

        assertThrows(IllegalArgumentException.class,
                () -> candidateService.updateCandidate(1L, request));
    }

    @Test
    void updateCandidate_shouldThrow_whenCandidateDoesNotExist() {
        authenticateAsAdmin();
        doReturn(Optional.empty()).when(candidateRepo).findById(1L);

        assertThrows(ResourceNotFoundException.class,
                () -> candidateService.updateCandidate(1L, emptyUpdateRequest()));
    }

    @Test
    void updateCandidate_shouldUpdateCandidateFields() {
        authenticateAsAdmin();
        CandidateUpdateRequestDto request = mock(CandidateUpdateRequestDto.class);
        Candidate candidate = candidateWithUser(1L, 20L);
        User user = candidate.getUser();

        doReturn("Updated Name").when(request).getFullname();
        doReturn("new-resume.pdf").when(request).getResumeUrl();
        doReturn("Java, SQL").when(request).getSkills();
        doReturn(3).when(request).getExperience();
        doReturn(Optional.of(candidate)).when(candidateRepo).findById(1L);
        doReturn(candidate).when(candidateRepo).save(candidate);

        var result = candidateService.updateCandidate(1L, request);

        assertNotNull(result);
        verify(userRepo).save(user);
        verify(candidateRepo).save(candidate);
    }

    // 6. Delete candidate

    @Test
    void deleteCandidate_shouldDeleteCandidate() {
        Candidate candidate = mock(Candidate.class);
        doReturn(Optional.of(candidate)).when(candidateRepo).findById(1L);

        candidateService.deleteCandidate(1L);

        verify(candidateRepo).delete(candidate);
    }

    @Test
    void deleteCandidate_shouldThrow_whenCandidateDoesNotExist() {
        doReturn(Optional.empty()).when(candidateRepo).findById(99L);

        assertThrows(ResourceNotFoundException.class,
                () -> candidateService.deleteCandidate(99L));
    }

    // 7. Candidate dashboard

    @Test
    void getCandidateDashboard_shouldReturnApplicationCounts() {
        authenticateAs("CANDIDATE", 20L);
        doReturn(Optional.of(mock(Candidate.class)))
                .when(candidateRepo).findByUserId(20L);
        doReturn(8L).when(applicationRepo).countByCandidate_User_Id(20L);
        doReturn(2L).when(applicationRepo).countByCandidate_User_IdAndStatus(
                20L, ApplicationStatus.UNDER_REVIEW);
        doReturn(3L).when(applicationRepo).countByCandidate_User_IdAndStatus(
                20L, ApplicationStatus.SHORTLISTED);
        doReturn(1L).when(applicationRepo).countByCandidate_User_IdAndStatus(
                20L, ApplicationStatus.REJECTED);
        doReturn(1L).when(applicationRepo).countByCandidate_User_IdAndStatus(
                20L, ApplicationStatus.HIRED);

        var result = candidateService.getCandidateDashboard();

        assertNotNull(result);
    }

    @Test
    void getCandidateDashboard_shouldThrow_whenCandidateProfileMissing() {
        authenticateAs("CANDIDATE", 20L);
        doReturn(Optional.empty()).when(candidateRepo).findByUserId(20L);

        assertThrows(ResourceNotFoundException.class,
                () -> candidateService.getCandidateDashboard());
    }

    // 8. Resume upload

    @Test
    void uploadResume_shouldStoreResumeAndUpdateCandidate() throws IOException {
        authenticateAs("CANDIDATE", 20L);
        Candidate candidate = mock(Candidate.class);
        MultipartFile file = mock(MultipartFile.class);
        doReturn(Optional.of(candidate)).when(candidateRepo).findByUserId(20L);
        doReturn("stored-resume.pdf").when(resumeStorageService).storeFile(file);

        String result = candidateService.uploadResume(file);

        assertEquals("stored-resume.pdf", result);
        verify(candidate).setResumeUrl("stored-resume.pdf");
        verify(candidateRepo).save(candidate);
    }

    @Test
    void uploadResume_shouldThrow_whenCandidateProfileMissing() throws IOException {
        authenticateAs("CANDIDATE", 20L);
        MultipartFile file = mock(MultipartFile.class);
        doReturn(Optional.empty()).when(candidateRepo).findByUserId(20L);

        assertThrows(ResourceNotFoundException.class,
                () -> candidateService.uploadResume(file));
    }

    // 9. Resume download

    @Test
    void downloadResume_shouldReturnResource() {
        authenticateAs("CANDIDATE", 20L);
        Candidate candidate = mock(Candidate.class);
        Resource resource = mock(Resource.class);
        doReturn(Optional.of(candidate)).when(candidateRepo).findByUserId(20L);
        doReturn("stored-resume.pdf").when(candidate).getResumeUrl();
        doReturn(resource).when(resumeStorageService)
                .loadFileAsResource("stored-resume.pdf");

        Resource result = candidateService.downloadResume();

        assertSame(resource, result);
    }

    @Test
    void downloadResume_shouldThrow_whenCandidateProfileMissing() {
        authenticateAs("CANDIDATE", 20L);
        doReturn(Optional.empty()).when(candidateRepo).findByUserId(20L);

        assertThrows(ResourceNotFoundException.class,
                () -> candidateService.downloadResume());
    }

    @Test
    void downloadResume_shouldThrow_whenNoResumeUploaded() {
        authenticateAs("CANDIDATE", 20L);
        Candidate candidate = mock(Candidate.class);
        doReturn(Optional.of(candidate)).when(candidateRepo).findByUserId(20L);
        doReturn(" ").when(candidate).getResumeUrl();

        assertThrows(ResourceNotFoundException.class,
                () -> candidateService.downloadResume());
    }

    // 10. Resume replace

    @Test
    void replaceResume_shouldStoreNewResumeAndDeleteOldResume() throws IOException {
        authenticateAs("CANDIDATE", 20L);
        Candidate candidate = mock(Candidate.class);
        MultipartFile file = mock(MultipartFile.class);
        doReturn(Optional.of(candidate)).when(candidateRepo).findByUserId(20L);
        doReturn("old-resume.pdf").when(candidate).getResumeUrl();
        doReturn("new-resume.pdf").when(resumeStorageService).storeFile(file);

        String result = candidateService.replaceResume(file);

        assertEquals("new-resume.pdf", result);
        verify(candidate).setResumeUrl("new-resume.pdf");
        verify(candidateRepo).save(candidate);
        verify(resumeStorageService).deleteFile("old-resume.pdf");
    }

    @Test
    void replaceResume_shouldNotDeleteOldResume_whenNoOldResumeExists() throws IOException {
        authenticateAs("CANDIDATE", 20L);
        Candidate candidate = mock(Candidate.class);
        MultipartFile file = mock(MultipartFile.class);
        doReturn(Optional.of(candidate)).when(candidateRepo).findByUserId(20L);
        doReturn(null).when(candidate).getResumeUrl();
        doReturn("new-resume.pdf").when(resumeStorageService).storeFile(file);

        candidateService.replaceResume(file);

        verify(resumeStorageService, never()).deleteFile(anyString());
    }

    // 11. Resume delete

    @Test
    void deleteResume_shouldDeleteStoredResumeAndClearDatabaseField() throws IOException {
        authenticateAs("CANDIDATE", 20L);
        Candidate candidate = mock(Candidate.class);
        doReturn(Optional.of(candidate)).when(candidateRepo).findByUserId(20L);
        doReturn("stored-resume.pdf").when(candidate).getResumeUrl();

        candidateService.deleteResume();

        verify(resumeStorageService).deleteFile("stored-resume.pdf");
        verify(candidate).setResumeUrl(null);
        verify(candidateRepo).save(candidate);
    }

    @Test
    void deleteResume_shouldThrow_whenCandidateProfileMissing() throws IOException {
        authenticateAs("CANDIDATE", 20L);
        doReturn(Optional.empty()).when(candidateRepo).findByUserId(20L);

        assertThrows(ResourceNotFoundException.class,
                () -> candidateService.deleteResume());
    }

    @Test
    void deleteResume_shouldThrow_whenNoResumeUploaded() throws IOException {
        authenticateAs("CANDIDATE", 20L);
        Candidate candidate = mock(Candidate.class);
        doReturn(Optional.of(candidate)).when(candidateRepo).findByUserId(20L);
        doReturn(null).when(candidate).getResumeUrl();

        assertThrows(ResourceNotFoundException.class,
                () -> candidateService.deleteResume());
    }
}