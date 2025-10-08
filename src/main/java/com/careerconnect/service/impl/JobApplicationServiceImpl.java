package com.careerconnect.service.impl;

import com.careerconnect.dto.JobApplicationResponseDto;
import com.careerconnect.dto.JobResponseDto;
import com.careerconnect.dto.UserInfoDto;
import com.careerconnect.entities.Job;
import com.careerconnect.entities.JobApplication;
import com.careerconnect.entities.JobApplicationStatusHistory;
import com.careerconnect.entities.User;
import com.careerconnect.enums.ApplicationStatus;
import com.careerconnect.repositories.JobApplicationRepository;
import com.careerconnect.repositories.JobDataRepository;
import com.careerconnect.repositories.UserRepository;
import com.careerconnect.security.services.UserDetailsImpl;
import com.careerconnect.service.EmailService;
import com.careerconnect.service.JobApplicationService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class JobApplicationServiceImpl implements JobApplicationService {
    private final EmailService emailService;
    private final ModelMapper modelMapper;
    private final UserRepository userRepository;
    private final JobDataRepository jobRepository;
    private final JobApplicationRepository jobApplicationRepository;

    @Override
    @Transactional
    public JobApplicationResponseDto applyForJob(Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new EntityNotFoundException("Job not found"));

        UserDetailsImpl principal = (UserDetailsImpl) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        User candidate = userRepository.findById(principal.getId())
                .orElseThrow(() -> new EntityNotFoundException("Candidate not found"));

        Optional<JobApplication> lastApplicationOpt = jobApplicationRepository
                .findTopByJobIdAndCandidateIdAndIsActiveTrueOrderByAppliedAtDesc(jobId, candidate.getId());

        if (lastApplicationOpt.isPresent()) {
            JobApplication lastApplication = lastApplicationOpt.get();
            if (lastApplication.getStatus() != ApplicationStatus.REJECTED) {
                throw new BadCredentialsException("You have already applied for this job");
            }
        }

        JobApplication newApplication = new JobApplication();
        newApplication.setJob(job);
        newApplication.setCandidate(candidate);
        newApplication.setStatus(ApplicationStatus.APPLIED);

        JobApplicationStatusHistory history = new JobApplicationStatusHistory();
        history.setJobApplication(newApplication);
        history.setStatus(ApplicationStatus.APPLIED);
        history.setChangedBy(candidate);

        newApplication.setStatusHistory(List.of(history));

        JobApplication savedApplication = jobApplicationRepository.save(newApplication);

        emailService.sendApplicationEmails(candidate, job.getRecruiter(), job);

        return mapToJobApplicationResponseDto(savedApplication);
    }



    public JobApplicationResponseDto mapToJobApplicationResponseDto(JobApplication application) {
        JobApplicationResponseDto response = new JobApplicationResponseDto();
        response.setId(application.getId());
        response.setAppliedAt(application.getAppliedAt());
        response.setStatus(application.getStatus());
        response.setJob(modelMapper.map(application.getJob(), JobResponseDto.class));
        response.setRecruiter(modelMapper.map(application.getJob().getRecruiter(), UserInfoDto.class));
        response.setCandidate(modelMapper.map(application.getCandidate(), UserInfoDto.class));
        return response;
    }

    @Override
    public List<JobApplicationResponseDto> getAllApplications(Pageable pageable) {
        return jobApplicationRepository.findAll(pageable)
                .map(this::mapToJobApplicationResponseDto)
                .getContent();
    }
    @Override
    @Transactional
    public JobApplicationResponseDto updateApplicationStatus(Long applicationId, String status) {

        JobApplication application = jobApplicationRepository.findByIdWithJobAndRecruiter(applicationId)
                .orElseThrow(() -> new EntityNotFoundException("Application not found"));

        UserDetailsImpl loggedInUser = (UserDetailsImpl) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Long loggedInUserId = loggedInUser.getId();


        if (!application.getJob().getRecruiter().getId().equals(loggedInUserId)) {
            throw new AccessDeniedException("You are not allowed to update this application");
        }

        ApplicationStatus newStatus = ApplicationStatus.valueOf(status.toUpperCase());

        ApplicationStatus currentStatus = application.getStatus();
        if (currentStatus == newStatus) {
            throw new BadCredentialsException("This application is already " + currentStatus);
        }

        application.setStatus(newStatus);

        JobApplicationStatusHistory history = new JobApplicationStatusHistory();
        history.setJobApplication(application);
        history.setStatus(newStatus);
        history.setChangedBy(application.getJob().getRecruiter());
        application.getStatusHistory().add(history);

        JobApplication updatedApplication = jobApplicationRepository.save(application);

        emailService.sendStatusUpdateEmail(updatedApplication.getCandidate(), updatedApplication.getJob(), status);

        return mapToJobApplicationResponseDto(updatedApplication);
    }


    @Override
    public List<JobApplicationResponseDto> getRecruiterApplications(Pageable pageable) {
        UserDetailsImpl user = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Page<JobApplication> applicationsPage = jobApplicationRepository
                .findByRecruiterIdOrderByAppliedAtDesc(user.getId(), pageable);

        return applicationsPage.stream()
                .map(this::mapToJobApplicationResponseDto)
                .toList();
    }

    @Override
    public List<JobApplicationResponseDto> getCandidateApplications(Pageable pageable) {
        UserDetailsImpl user = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        Page<JobApplication> applicationsPage = jobApplicationRepository
                .findByCandidateIdAndIsActiveTrueOrderByAppliedAtDesc(user.getId(), pageable);

        return applicationsPage.stream()
                .map(this::mapToJobApplicationResponseDto)
                .toList();
    }
}
