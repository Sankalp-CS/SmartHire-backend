package com.smarthire.dto.request;

import com.smarthire.entity.Role;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserRequestDto {
	
	@NotBlank(message = "Full name is required")
    private String fullname;
    
	@NotBlank(message = "Email is required")
	@Email(message = "Enter a valid email address")
	private String email;
	
	@NotBlank(message = "Password is required")
	@Size(min = 8, message = "Password must contain at least 8 characters")
    private String password;
	
	@NotNull(message = "Role is required")
    private Role role;
}