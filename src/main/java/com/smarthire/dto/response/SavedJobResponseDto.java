
package com.smarthire.dto.response;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SavedJobResponseDto {

    private Long id;

    private Long candidateId;

    private Long jobId;

    private String jobTitle;

    private String location;

    private Instant savedAt;
}
