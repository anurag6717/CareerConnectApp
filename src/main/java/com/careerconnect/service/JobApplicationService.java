package com.careerconnect.service;

import com.careerconnect.dto.JobApplicationResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface JobApplicationService {
    JobApplicationResponseDto applyForJob(Long jobId);
    List<JobApplicationResponseDto> getAllApplications(Pageable pageable);
    List<JobApplicationResponseDto> getRecruiterApplications(Pageable pageable);
    List<JobApplicationResponseDto> getCandidateApplications(Pageable pageable);
    JobApplicationResponseDto updateApplicationStatus(Long applicationId, String status, Long loggedInUserId);
}
