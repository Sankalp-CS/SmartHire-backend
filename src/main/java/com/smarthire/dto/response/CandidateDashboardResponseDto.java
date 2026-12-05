package com.smarthire.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CandidateDashboardResponseDto {

    private long totalApplications;
    private long applicationsUnderReview;
    private long shortlistedApplications;
    private long rejectedApplications;
    private long hiredApplications;
}