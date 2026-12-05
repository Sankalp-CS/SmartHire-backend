
package com.smarthire.dto.response;

import java.time.Instant;

import com.smarthire.entity.ApplicationStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApplicationResponseDto {

    private Long id;

    private Long candidateId;
    private String candidateName;
    private String candidateEmail;

    private Long jobId;
    private String jobTitle;

    private ApplicationStatus status;

    private Instant appliedAt;

    private String resumeUrl;
    private String recruiterFeedback;
}
