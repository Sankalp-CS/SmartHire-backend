
package com.smarthire.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.smarthire.entity.JobType;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JobRequestDto {
	
	@NotNull(message = "Job Title is required")
    private String title;

    private String description;
    
    @NotBlank(message = "Job location is required")
    private String location;
    
    @NotNull(message = "Salary is required")
    @PositiveOrZero(message = "Salary cannot be negative")
    private BigDecimal salary;
    
    @NotNull(message = "Company ID is required")
    private Long companyId;
    
    @NotNull(message = "Recruiter ID is required")
    private Long recruiterId;
    
    @NotNull(message = "Expiry date is required")
    @FutureOrPresent(message = "Expiry date cannot be in the past")
    private LocalDate expiryDate;
    
    @NotNull(message = "Experience is required")
    @PositiveOrZero(message = "Experience cannot be negative")
    private Integer experienceRequired;

    @NotNull(message = "Job type is required")
    private JobType jobType;
}
