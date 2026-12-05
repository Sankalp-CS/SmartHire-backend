package com.smarthire.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.smarthire.dto.request.UserRequestDto;
import com.smarthire.dto.request.UserUpdateRequestDto;
import com.smarthire.dto.response.UserResponseDto;
import com.smarthire.entity.Role;
import com.smarthire.entity.User;
import com.smarthire.exception.DuplicateResourceException;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.repository.CandidateRepository;
import com.smarthire.repository.RecruiterRepository;
import com.smarthire.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@Service
public class UserService {
		private final UserRepository userRepo;
		private final RecruiterRepository recruiterRepo;
		private final CandidateRepository candidateRepo;
		private final PasswordEncoder passwordEncoder;
		
		private static final Logger logger =
		        LoggerFactory.getLogger(UserService.class);
		
		
		public UserService(UserRepository userRepo, RecruiterRepository recruiterRepo,
				CandidateRepository candidateRepo, PasswordEncoder passwordEncoder) {
			super();
			this.userRepo = userRepo;
			this.recruiterRepo = recruiterRepo;
			this.candidateRepo = candidateRepo;
			this.passwordEncoder = passwordEncoder;
		}

		public Optional<UserResponseDto> getUserByEmail(String email){
			logger.info("Fetching user by email");
			return userRepo.findByEmail(email).map(this::convertToDto);
		}
		
		public List<UserResponseDto> getUserByRole(Role role){
			logger.info("Fetching users by role: {}", role);
			return userRepo
					.findByRole(role).stream().map(this::convertToDto).collect(Collectors.toList());
		}
		
		
		 public Optional<UserResponseDto> getUserById(Long id) {
			 logger.info("Fetching user by ID: {}", id);
		        return userRepo.findById(id).map(this::convertToDto);
		    }

	
		
		public boolean isEmailRegistered(String email) {
			return userRepo.existsByEmail(email);
		}
		
		
		public UserResponseDto createUser(UserRequestDto request) {
			 if (request == null) {
			        throw new IllegalArgumentException("User request cannot be null");
			    }

			    if (userRepo.existsByEmail(request.getEmail())) {
			        throw new DuplicateResourceException("Email already exists");
			    }

			    if (request.getRole() == null || request.getRole() == Role.ADMIN) {
			        throw new IllegalArgumentException("Invalid registration role");
			    }
			    User user=new User();
			    user.setFullname(request.getFullname());
			    user.setEmail(request.getEmail());
			    user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
			    user.setRole(request.getRole());

			    User savedUser = userRepo.save(user);
			    logger.info("New user registered successfully. User ID: {}, Role: {}",
			            savedUser.getId(), savedUser.getRole());
			return convertToDto(savedUser);
		}
		
		public List<UserResponseDto> getAllUsers() {
			 logger.info("Fetching all users");
		    return userRepo.findAll().stream().map(this::convertToDto).collect(Collectors.toList());

		}
		

		public UserResponseDto updateUser(Long id, UserUpdateRequestDto request) {

		    if (request == null) {
		        throw new IllegalArgumentException("Update request cannot be null");
		    }

		    User existingUser = userRepo.findById(id)
		            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

		    if (request.getEmail() != null &&
		            !request.getEmail().equals(existingUser.getEmail())) {

		        if (userRepo.existsByEmail(request.getEmail())) {
		            throw new DuplicateResourceException("Email already exists");
		        }

		        existingUser.setEmail(request.getEmail());
		    }

		    if (request.getFullname() != null) {
		        existingUser.setFullname(request.getFullname());
		    }

		    User updatedUser = userRepo.save(existingUser);
		    logger.info("User profile updated. User ID: {}",
		            updatedUser.getId());

		    return convertToDto(updatedUser);
		}
		
		
		public void deleteUser(Long id) {

		    User existingUser = userRepo.findById(id)
		            .orElseThrow(() ->
		                    new ResourceNotFoundException("User not found"));

		    if (candidateRepo.findByUserId(id).isPresent()) {
		        throw new DuplicateResourceException(
		                "Cannot delete user because a candidate profile is associated with this user");
		    }

		    if (recruiterRepo.findByUserId(id).isPresent()) {
		        throw new DuplicateResourceException(
		                "Cannot delete user because a recruiter profile is associated with this user");
		    }
		    

		    userRepo.delete(existingUser);
		    logger.info("User deleted successfully. User ID: {}",
		            existingUser.getId());
		}
		
		private UserResponseDto convertToDto(User user) {

		    UserResponseDto dto = new UserResponseDto();

		    dto.setId(user.getId());
		    dto.setFullname(user.getFullname());
		    dto.setEmail(user.getEmail());
		    dto.setRole(user.getRole());

		    return dto;
		}

		
}
