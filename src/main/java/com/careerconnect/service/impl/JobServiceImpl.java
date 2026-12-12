package com.careerconnect.service.impl;

import com.careerconnect.dto.JobRequestDto;
import com.careerconnect.dto.JobResponseDto;
import com.careerconnect.entities.Job;
import com.careerconnect.entities.User;
import com.careerconnect.repositories.JobDataRepository;
import com.careerconnect.repositories.UserRepository;
import com.careerconnect.security.services.UserDetailsImpl;
import com.careerconnect.service.JobService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class JobServiceImpl implements JobService {
private final UserRepository userRepository;
private final ModelMapper modelMapper;
private final JobDataRepository jobRepository;

    @Override
    public JobResponseDto createJob(JobRequestDto jobRequestDto) {
        UserDetailsImpl user = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User recruiter = userRepository.findById(user.getId())
                .orElseThrow(() -> new EntityNotFoundException("Recruiter not found"));
        Job job = new Job();
        job.setTitle(jobRequestDto.getTitle());
        job.setDescription(jobRequestDto.getDescription());
        job.setRecruiter(recruiter);

        Job savedJob = jobRepository.save(job);

        JobResponseDto jobDto = modelMapper.map(savedJob, JobResponseDto.class);

        return jobDto;
    }

    @Override
    public JobResponseDto updateJob(JobRequestDto jobRequestDto, Long id) {
        UserDetailsImpl user = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User recruiter = userRepository.findById(user.getId())
                .orElseThrow(() -> new EntityNotFoundException("Recruiter not found"));

        Job job = jobRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new EntityNotFoundException("Job not found"));

        if (!recruiter.getId().equals(job.getRecruiter().getId())) {
            throw new EntityNotFoundException("You cannot update others job");
        }

        job.setTitle(jobRequestDto.getTitle());
        job.setDescription(jobRequestDto.getDescription());

        Job savedJob = jobRepository.save(job);

        JobResponseDto jobDto = modelMapper.map(savedJob, JobResponseDto.class);
        return jobDto;
    }

    @Override
    public List<JobResponseDto> getAllJobs(Pageable pageable) {
        return jobRepository
                .findActiveJobsOrderByCreatedAtDesc(pageable)
                .stream()
                .map(j -> modelMapper.map(j, JobResponseDto.class))
                .toList();
    }

    @Override
    public JobResponseDto getJobById(Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new EntityNotFoundException("Job not found"));
        JobResponseDto jobDto = modelMapper.map(job, JobResponseDto.class);
        return jobDto;
    }

    @Override
    @Transactional
    public JobResponseDto deleteJob(Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new EntityNotFoundException("Job not found"));
        UserDetailsImpl user = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User recruiter = userRepository.findByIdAndIsActiveTrue(user.getId()).orElseThrow(() -> new EntityNotFoundException("User Not Found"));
        boolean isAdmin = recruiter.getUserRoles().stream().anyMatch(r -> r.getName().equals("ADMIN"));
        if (recruiter.equals(job.getRecruiter()) || isAdmin) {
            job.setIsActive(false);
            Job job2= jobRepository.save(job);
            JobResponseDto jobDto = modelMapper.map(job2, JobResponseDto.class);
            return jobDto;
        } else {
            throw new IllegalArgumentException("You Don't Have Access to delete this Job!");
        }
    }

    @Override
    public List<JobResponseDto> getJobsByRecruiter(Pageable pageable) {
        UserDetailsImpl user = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return jobRepository.findByRecruiterIdAndIsActiveTrueOrderByCreatedAtDesc(user.getId(), pageable)
                 .stream()
                 .map(j -> modelMapper.map(j, JobResponseDto.class))
                 .toList();
    }
}
