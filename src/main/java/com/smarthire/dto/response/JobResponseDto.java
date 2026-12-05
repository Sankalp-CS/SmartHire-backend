
package com.smarthire.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.smarthire.entity.JobStatus;
import com.smarthire.entity.JobType;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JobResponseDto {

    private Long id;

    private String title;

    private String description;

    private String location;

    private BigDecimal salary;

    private Long companyId;

    private Long recruiterId;
    
    private JobStatus status;

    private LocalDate expiryDate;
    
    private Integer experienceRequired;

    private JobType jobType;
}
