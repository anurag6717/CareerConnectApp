package com.careerconnect.service;

import com.careerconnect.dto.JobRequestDto;
import com.careerconnect.dto.JobResponseDto;
import com.careerconnect.entities.Job;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface JobService {
    JobResponseDto createJob(JobRequestDto jobRequestDto);

    JobResponseDto updateJob(@Valid JobRequestDto jobRequestDto, Long id);

    List<JobResponseDto> getAllJobs(Pageable pageable);

    JobResponseDto getJobById(Long jobId);

    JobResponseDto deleteJob(Long jobId);

    List<JobResponseDto> getJobsByRecruiter(Pageable pageable);
}
