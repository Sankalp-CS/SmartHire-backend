package com.smarthire.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RecruiterRequestDto {
	
	@NotNull(message = "User ID is required")
    private Long userId;
	@NotNull(message = "Company ID is required")
    private Long companyId;
	
    private String designation;
}