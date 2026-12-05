package com.smarthire.service;

import static org.mockito.Mockito.*;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.smarthire.entity.Candidate;
import com.smarthire.entity.Recruiter;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.smarthire.repository.UserRepository;
import com.smarthire.repository.RecruiterRepository;
import com.smarthire.dto.request.UserRequestDto;
import com.smarthire.dto.request.UserUpdateRequestDto;
import com.smarthire.dto.response.UserResponseDto;
import com.smarthire.entity.Role;
import com.smarthire.entity.User;
import com.smarthire.exception.DuplicateResourceException;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.repository.CandidateRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepo;

    @Mock
    private RecruiterRepository recruiterRepo;

    @Mock
    private CandidateRepository candidateRepo;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void isEmailRegistered_shouldReturnTrue_whenEmailExists() {

        // Arrange
        String email = "test@gmail.com";
        when(userRepo.existsByEmail(email)).thenReturn(true);

        // Act
        boolean result = userService.isEmailRegistered(email);

        // Assert
        assertTrue(result);
        verify(userRepo).existsByEmail(email);
    }
    @Test
    void isEmailRegistered_shouldReturnFalse_whenEmailDoesNotExist() {

        // Arrange
        String email = "unknown@gmail.com";
        when(userRepo.existsByEmail(email)).thenReturn(false);

        // Act
        boolean result = userService.isEmailRegistered(email);

        // Assert
        assertFalse(result);
        verify(userRepo).existsByEmail(email);
    }
    @Test
    void createUser_shouldCreateUserSuccessfully() {

        // Arrange
        UserRequestDto request = new UserRequestDto();
        request.setFullname("Test User");
        request.setEmail("test@gmail.com");
        request.setPassword("password123");
        request.setRole(Role.CANDIDATE);

        when(userRepo.existsByEmail("test@gmail.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setFullname("Test User");
        savedUser.setEmail("test@gmail.com");
        savedUser.setPasswordHash("encodedPassword");
        savedUser.setRole(Role.CANDIDATE);

        when(userRepo.save(any(User.class))).thenReturn(savedUser);

        // Act
        UserResponseDto result = userService.createUser(request);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Test User", result.getFullname());
        assertEquals("test@gmail.com", result.getEmail());
        assertEquals(Role.CANDIDATE, result.getRole());

        verify(userRepo).save(any(User.class));
        verify(passwordEncoder).encode("password123");
    }
    @Test
    void createUser_shouldThrowException_whenEmailAlreadyExists() {

        // Arrange
        UserRequestDto request = new UserRequestDto();
        request.setFullname("Test User");
        request.setEmail("test@gmail.com");
        request.setPassword("password123");
        request.setRole(Role.CANDIDATE);

        when(userRepo.existsByEmail("test@gmail.com")).thenReturn(true);

        // Act & Assert
        assertThrows(
            DuplicateResourceException.class,
            () -> userService.createUser(request)
        );

        verify(userRepo).existsByEmail("test@gmail.com");
        verify(userRepo, never()).save(any(User.class));
    }
    @Test
    void createUser_shouldThrowException_whenRoleIsAdmin() {

        // Arrange
        UserRequestDto request = new UserRequestDto();
        request.setFullname("Test Admin");
        request.setEmail("admin@gmail.com");
        request.setPassword("password123");
        request.setRole(Role.ADMIN);

        when(userRepo.existsByEmail("admin@gmail.com")).thenReturn(false);

        // Act & Assert
        assertThrows(
            IllegalArgumentException.class,
            () -> userService.createUser(request)
        );

        verify(userRepo, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(anyString());
    }
    @Test
    void createUser_shouldThrowException_whenRequestIsNull() {

        // Act & Assert
        assertThrows(
            IllegalArgumentException.class,
            () -> userService.createUser(null)
        );

        verifyNoInteractions(userRepo);
        verifyNoInteractions(passwordEncoder);
    }
    @Test
    void updateUser_shouldUpdateUserSuccessfully() {

        // Arrange
        Long userId = 1L;

        User existingUser = new User();
        existingUser.setId(userId);
        existingUser.setFullname("Old Name");
        existingUser.setEmail("old@gmail.com");
        existingUser.setRole(Role.CANDIDATE);

        UserUpdateRequestDto request = new UserUpdateRequestDto();
        request.setFullname("Updated Name");
        request.setEmail("updated@gmail.com");

        when(userRepo.findById(userId)).thenReturn(Optional.of(existingUser));
        when(userRepo.existsByEmail("updated@gmail.com")).thenReturn(false);
        when(userRepo.save(any(User.class))).thenReturn(existingUser);

        // Act
        UserResponseDto result = userService.updateUser(userId, request);

        // Assert
        assertNotNull(result);
        assertEquals("Updated Name", result.getFullname());
        assertEquals("updated@gmail.com", result.getEmail());

        verify(userRepo).save(existingUser);
    }
    @Test
    void updateUser_shouldThrowException_whenUserNotFound() {

        // Arrange
        Long userId = 99L;

        UserUpdateRequestDto request = new UserUpdateRequestDto();
        request.setFullname("Updated Name");

        when(userRepo.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
            ResourceNotFoundException.class,
            () -> userService.updateUser(userId, request)
        );

        verify(userRepo, never()).save(any(User.class));
    }
    @Test
    void updateUser_shouldThrowException_whenEmailAlreadyExists() {

        // Arrange
        Long userId = 1L;

        User existingUser = new User();
        existingUser.setId(userId);
        existingUser.setFullname("Old Name");
        existingUser.setEmail("old@gmail.com");
        existingUser.setRole(Role.CANDIDATE);

        UserUpdateRequestDto request = new UserUpdateRequestDto();
        request.setEmail("existing@gmail.com");

        when(userRepo.findById(userId)).thenReturn(Optional.of(existingUser));
        when(userRepo.existsByEmail("existing@gmail.com")).thenReturn(true);

        // Act & Assert
        assertThrows(
            DuplicateResourceException.class,
            () -> userService.updateUser(userId, request)
        );

        verify(userRepo, never()).save(any(User.class));
    }
    @Test
    void updateUser_shouldThrowException_whenRequestIsNull() {

        assertThrows(
            IllegalArgumentException.class,
            () -> userService.updateUser(1L, null)
        );

        verifyNoInteractions(userRepo);
    }
    @Test
    void deleteUser_shouldThrowException_whenRecruiterProfileExists() {

        User user = new User();
        user.setId(1L);

        when(userRepo.findById(1L)).thenReturn(Optional.of(user));
        when(candidateRepo.findByUserId(1L)).thenReturn(Optional.empty());
        when(recruiterRepo.findByUserId(1L))
                .thenReturn(Optional.of(new com.smarthire.entity.Recruiter()));

        assertThrows(
            DuplicateResourceException.class,
            () -> userService.deleteUser(1L)
        );

        verify(userRepo, never()).delete(any(User.class));
    }
    @Test
    void deleteUser_shouldThrowException_whenCandidateProfileExists() {

        User user = new User();
        user.setId(1L);

        when(userRepo.findById(1L)).thenReturn(Optional.of(user));
        when(candidateRepo.findByUserId(1L))
                .thenReturn(Optional.of(new com.smarthire.entity.Candidate()));

        assertThrows(
            DuplicateResourceException.class,
            () -> userService.deleteUser(1L)
        );

        verify(userRepo, never()).delete(any(User.class));
    }
    @Test
    void deleteUser_shouldThrowException_whenUserNotFound() {

        when(userRepo.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
            ResourceNotFoundException.class,
            () -> userService.deleteUser(99L)
        );

        verify(userRepo, never()).delete(any(User.class));
    }
    @Test
    void deleteUser_shouldDeleteUserSuccessfully() {

        User user = new User();
        user.setId(1L);

        when(userRepo.findById(1L)).thenReturn(Optional.of(user));
        when(candidateRepo.findByUserId(1L)).thenReturn(Optional.empty());
        when(recruiterRepo.findByUserId(1L)).thenReturn(Optional.empty());

        assertDoesNotThrow(() -> userService.deleteUser(1L));

        verify(userRepo).delete(user);
    }
    @Test
    void getAllUsers_shouldReturnAllUsers() {

        User user1 = new User();
        user1.setId(1L);
        user1.setFullname("User One");
        user1.setEmail("one@gmail.com");
        user1.setRole(Role.CANDIDATE);

        User user2 = new User();
        user2.setId(2L);
        user2.setFullname("User Two");
        user2.setEmail("two@gmail.com");
        user2.setRole(Role.RECRUITER);

        when(userRepo.findAll()).thenReturn(List.of(user1, user2));

        List<UserResponseDto> result = userService.getAllUsers();

        assertEquals(2, result.size());
        assertEquals("User One", result.get(0).getFullname());
        assertEquals("User Two", result.get(1).getFullname());
    }
    @Test
    void getUserByRole_shouldReturnMatchingUsers() {

        User user = new User();
        user.setId(1L);
        user.setFullname("Candidate");
        user.setEmail("candidate@gmail.com");
        user.setRole(Role.CANDIDATE);

        when(userRepo.findByRole(Role.CANDIDATE))
                .thenReturn(List.of(user));

        List<UserResponseDto> result =
                userService.getUserByRole(Role.CANDIDATE);

        assertEquals(1, result.size());
        assertEquals(Role.CANDIDATE, result.get(0).getRole());
    }
    @Test
    void getUserById_shouldReturnUser_whenUserExists() {

        User user = new User();
        user.setId(1L);
        user.setFullname("Test User");
        user.setEmail("test@gmail.com");
        user.setRole(Role.CANDIDATE);

        when(userRepo.findById(1L)).thenReturn(Optional.of(user));

        Optional<UserResponseDto> result = userService.getUserById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
    }
    @Test
    void getUserByEmail_shouldReturnUser_whenEmailExists() {

        User user = new User();
        user.setId(1L);
        user.setFullname("Test User");
        user.setEmail("test@gmail.com");
        user.setRole(Role.CANDIDATE);

        when(userRepo.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(user));

        Optional<UserResponseDto> result =
                userService.getUserByEmail("test@gmail.com");

        assertTrue(result.isPresent());
        assertEquals("Test User", result.get().getFullname());
        assertEquals("test@gmail.com", result.get().getEmail());
    }
    
}