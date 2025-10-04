package com.careerconnect.service.Impl;

import com.careerconnect.dto.JobRequestDto;
import com.careerconnect.dto.JobResponseDto;
import com.careerconnect.entities.Job;
import com.careerconnect.entities.User;
import com.careerconnect.repositories.JobDataRepository;
import com.careerconnect.repositories.UserRepository;
import com.careerconnect.security.services.UserDetailsImpl;
import com.careerconnect.service.JobService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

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

        return modelMapper.map(savedJob, JobResponseDto.class);
    }
    @Override
    public JobResponseDto updateJob(JobRequestDto jobRequestDto, Long id) {
        UserDetailsImpl user = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User recruiter = userRepository.findById(user.getId())
                .orElseThrow(() -> new EntityNotFoundException("Recruiter not found"));

        Job job = jobRepository.findByIdAndIsActiveTrue(id).orElseThrow(() -> new EntityNotFoundException("Job not found"));
        job.setTitle(jobRequestDto.getTitle());
        job.setDescription(jobRequestDto.getDescription());
        if (recruiter.equals(job.getRecruiter())) {
            job.setRecruiter(recruiter);
            Job savedJob = jobRepository.save(job);
            return modelMapper.map(savedJob, JobResponseDto.class);
        }
        else {
            throw  new EntityNotFoundException("You cannot update others job");
        }
    }

    @Override
    public List<JobResponseDto> getAllJobs(Pageable pageable) {
        return jobRepository
                .findActiveJobsOrderByCreatedAtDesc(pageable)
                .stream()
                .map(j -> modelMapper.map(j, JobResponseDto.class))
                .toList();
    }
}
