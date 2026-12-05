package com.smarthire.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CompanyRequestDto {
	
	@NotBlank(message = "Company name is required")
	@Size(max = 100, message = "Company name cannot exceed 100 characters")
    private String name;
	
	@Size(max = 255, message = "Website URL cannot exceed 255 characters")
    private String website;
	
	@Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;
}