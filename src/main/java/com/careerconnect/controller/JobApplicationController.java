package com.careerconnect.controller;

import com.careerconnect.dto.ApplicationStatusDto;
import com.careerconnect.dto.JobApplicationResponseDto;
import com.careerconnect.exception.ApiResponse;
import com.careerconnect.security.services.UserDetailsImpl;
import com.careerconnect.service.ExportService;
import com.careerconnect.service.JobApplicationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.util.List;

@RestController
@RequestMapping("/applications")
@RequiredArgsConstructor
public class JobApplicationController {

    private final JobApplicationService jobApplicationService;
    private final ExportService exportService;

    @PreAuthorize("hasRole('CANDIDATE')")
    @PostMapping("/apply/{jobId}")
    public ResponseEntity<ApiResponse<JobApplicationResponseDto>> applyForJob(@PathVariable Long jobId) {
        JobApplicationResponseDto jobApplicationResponseDto = jobApplicationService.applyForJob(jobId);
        ApiResponse<JobApplicationResponseDto> apiResponse = new ApiResponse<>(jobApplicationResponseDto);
        return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/applications")
    public ResponseEntity<ApiResponse<List<JobApplicationResponseDto>>> getAllApplications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);

        List<JobApplicationResponseDto> allApplications = jobApplicationService.getAllApplications(pageable);
        ApiResponse<List<JobApplicationResponseDto>> apiResponse = new ApiResponse<>(allApplications);
        return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
    }

    @PreAuthorize("hasRole('RECRUITER')")
    @GetMapping("/candidates")
    public ResponseEntity<ApiResponse<List<JobApplicationResponseDto>>> getRecruiterApplications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {
        Pageable pageable = PageRequest.of(page, size);
        List<JobApplicationResponseDto> recruiterApplications = jobApplicationService.getRecruiterApplications(pageable);
        ApiResponse<List<JobApplicationResponseDto>> apiResponse = new ApiResponse<>(recruiterApplications);
        return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
    }

    @PreAuthorize("hasRole('CANDIDATE')")
    @GetMapping("/my-applications")
    public ResponseEntity<ApiResponse<List<JobApplicationResponseDto>>> getMyApplications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        List<JobApplicationResponseDto> candidateApplications = jobApplicationService.getCandidateApplications(pageable);
        ApiResponse<List<JobApplicationResponseDto>> apiResponse = new ApiResponse<>(candidateApplications);
        return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
    }

    @PreAuthorize("hasRole('RECRUITER')")
    @PutMapping("/status/{applicationId}")
    public ResponseEntity<ApiResponse<JobApplicationResponseDto>> updateApplicationStatus(
            @PathVariable Long applicationId,
            @RequestBody @Valid ApplicationStatusDto statusDto) {

        UserDetailsImpl loggedInUser = (UserDetailsImpl) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Long loggedInUserId = loggedInUser.getId();
        JobApplicationResponseDto updatedApplication = jobApplicationService.updateApplicationStatus(applicationId, statusDto.getStatus(),loggedInUserId);
        ApiResponse<JobApplicationResponseDto> response = new ApiResponse<>(updatedApplication);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/export")
    public ResponseEntity<ByteArrayResource> exportApplications() {
        ByteArrayOutputStream outputStream = exportService.exportJobApplicationsToExcel(null);
        ByteArrayResource resource = new ByteArrayResource(outputStream.toByteArray());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=job_applications.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(outputStream.size())
                .body(resource);
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
    @GetMapping("/export/job/{jobId}")
    public ResponseEntity<ByteArrayResource> exportApplicationsByJob(@PathVariable Long jobId) {
        ByteArrayOutputStream outputStream = exportService.exportJobApplicationsToExcel(jobId);
        ByteArrayResource resource = new ByteArrayResource(outputStream.toByteArray());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=job_applications_By_JobId.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .contentLength(outputStream.size())
                .body(resource);
    }

}
