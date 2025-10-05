package com.careerconnect.repositories;


import com.careerconnect.entities.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JobDataRepository  extends JpaRepository<Job, Long> {
    Optional<Job> findByIdAndIsActiveTrue(Long id);

    @Query("SELECT j FROM Job j WHERE j.isActive = true ORDER BY j.createdAt DESC")
    Page<Job> findActiveJobsOrderByCreatedAtDesc(Pageable pageable);

    @Modifying
    @Query("Update Job j set j.isActive=false WHERE j.id = :id")
    void deActivate(Long id);

    @Query("SELECT j FROM Job j WHERE j.recruiter.id = :recruiterId AND j.isActive = true ORDER BY j.createdAt DESC")
    Page<Job> findByRecruiterIdAndIsActiveTrueOrderByCreatedAtDesc(@Param("recruiterId") Long recruiterId, Pageable pageable);
}
