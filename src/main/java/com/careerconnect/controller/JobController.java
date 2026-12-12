package com.careerconnect.controller;

import com.careerconnect.dto.JobRequestDto;
import com.careerconnect.dto.JobResponseDto;
import com.careerconnect.entities.Job;
import com.careerconnect.exception.ApiResponse;
import com.careerconnect.service.JobService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/jobs")
@RequiredArgsConstructor
public class JobController {
private final JobService jobService;

    @PreAuthorize("hasRole('RECRUITER')")
    @PostMapping
    public ResponseEntity<ApiResponse<JobResponseDto>> postJob(@Valid @RequestBody JobRequestDto jobRequestDto) {
        JobResponseDto job = jobService.createJob(jobRequestDto);
        ApiResponse<JobResponseDto> apiResponse = new ApiResponse<>(job);
        return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
    }

    @PreAuthorize("hasRole('RECRUITER')")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<JobResponseDto>> updateJob(@Valid @RequestBody JobRequestDto jobRequestDto, @PathVariable Long id) {
        JobResponseDto job = jobService.updateJob(jobRequestDto, id);
        ApiResponse<JobResponseDto> apiResponse = new ApiResponse<>(job);
        return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
    }


    @PreAuthorize("hasAnyRole('ADMIN','CANDIDATE')")
    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<JobResponseDto>>> getAllJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        List<JobResponseDto> jobs = jobService.getAllJobs(pageable);
        ApiResponse<List<JobResponseDto>> apiResponse = new ApiResponse<>(jobs);
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<JobResponseDto>> getJobByJobId(@PathVariable Long id) {
        JobResponseDto jobById = jobService.getJobById(id);
        ApiResponse<JobResponseDto> apiResponse = new ApiResponse<>(jobById);
        return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<JobResponseDto>> deleteJob(@PathVariable Long id) {
        JobResponseDto deletedJob =  jobService.deleteJob(id);

        ApiResponse<JobResponseDto> apiResponse = new ApiResponse<>();
        apiResponse.setData(deletedJob);

        return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
       // return ResponseEntity.ok(apiResponse);
    }


    @PreAuthorize("hasRole('RECRUITER')")
    @GetMapping
    public ResponseEntity<ApiResponse<List<JobResponseDto>>> getMyJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);

        List<JobResponseDto> jobsByRecruiter = jobService.getJobsByRecruiter(pageable);
        ApiResponse<List<JobResponseDto>> apiResponse = new ApiResponse<>(jobsByRecruiter);
        return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
    }
}
