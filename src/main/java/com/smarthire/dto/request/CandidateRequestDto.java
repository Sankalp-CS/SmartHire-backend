package com.smarthire.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CandidateRequestDto {

	@NotNull
	(message = "User ID is required")
    private Long userId;
    private String resumeUrl;
    private String skills;
    
    @Min(value = 0, message = "Experience cannot be negative")
    private Integer experience;
}