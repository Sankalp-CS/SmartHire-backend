
package com.smarthire.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApplicationRequestDto {
	
	@NotNull(message = "Candidate ID is required")
    private Long candidateId;
	
	
	@NotNull(message = "Job ID is required")
    private Long jobId;
    private String resumeUrl;
}
