package com.careerconnect.dto;

import com.careerconnect.enums.ApplicationStatus;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Getter
@Setter
public class JobApplicationResponseDto {
    private Long id;
    private LocalDateTime appliedAt;
    private JobResponseDto job;
    private ApplicationStatus status;
    private UserInfoDto recruiter;
    private UserInfoDto candidate;

}