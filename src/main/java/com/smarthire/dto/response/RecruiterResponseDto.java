package com.smarthire.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RecruiterResponseDto {

    private Long id;
    private Long userId;
    private String fullname;
    private String email;
    private String designation;
    private Long companyId;
}