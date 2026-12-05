package com.smarthire.dto.request;

import com.smarthire.entity.ApplicationStatus;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApplicationUpdateRequestDto {

    private ApplicationStatus status;

    @Size(max = 1000, message = "Recruiter feedback cannot exceed 1000 characters")
    private String recruiterFeedback;
}