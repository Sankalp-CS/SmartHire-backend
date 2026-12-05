package com.smarthire.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RecruiterDashboardResponseDto {

    private long totalJobs;

    private long activeJobs;

    private long totalApplications;

    private long shortlistedCandidates;
}