package com.careerconnect.repositories;

import com.careerconnect.entities.JobApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    //    Use @EntityGraph for paginated queries.
//    Use JOIN FETCH for non-paginated lists.

    @EntityGraph(attributePaths = {"job", "job.recruiter", "candidate"})
    List<JobApplication> findAllByIsActiveTrue();

    @EntityGraph(attributePaths = {"job", "job.recruiter", "candidate"})
    List<JobApplication> findAllByJobIdAndIsActiveTrue(Long id);

    Optional<JobApplication> findTopByJobIdAndCandidateIdAndIsActiveTrueOrderByAppliedAtDesc(Long jobId, Long candidateId);

     @EntityGraph(attributePaths = {"job", "job.recruiter", "candidate"})
    Page<JobApplication> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"job", "job.recruiter", "candidate"})
    @Query("SELECT ja FROM JobApplication ja JOIN ja.job j WHERE j.recruiter.id = :recruiterId AND ja.isActive = true ORDER BY ja.appliedAt DESC")
    Page<JobApplication> findByRecruiterIdOrderByAppliedAtDesc(@Param("recruiterId") Long recruiterId, Pageable pageable);

    @EntityGraph(attributePaths = {"job", "job.recruiter", "candidate"})
    @Query("SELECT ja FROM JobApplication ja WHERE ja.candidate.id = :candidateId AND ja.isActive = true ORDER BY ja.appliedAt DESC")
    Page<JobApplication> findByCandidateIdAndIsActiveTrueOrderByAppliedAtDesc(@Param("candidateId") Long candidateId, Pageable pageable);

    @Query("SELECT ja FROM JobApplication ja " +
            "JOIN FETCH ja.job j " +
            "JOIN FETCH j.recruiter " +
            "WHERE ja.id = :id")
    Optional<JobApplication> findByIdWithJobAndRecruiter(@Param("id") Long id);

}

