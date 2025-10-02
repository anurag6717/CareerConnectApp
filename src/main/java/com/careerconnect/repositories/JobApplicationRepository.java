package com.careerconnect.repositories;

import com.careerconnect.entities.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    List<JobApplication> findAllByIsActiveTrue();

    List<JobApplication> findAllByJobIdAndIsActiveTrue(Long id);

}