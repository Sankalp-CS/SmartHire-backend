package com.smarthire.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CandidateUpdateRequestDto {

    private String fullname;
    private String resumeUrl;
    private String skills;
    private Integer experience;
}