package com.careerconnect.repositories;

import com.careerconnect.entities.JobApplicationStatusHistory;
import com.careerconnect.enums.ApplicationStatus;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.Optional;

public interface JobApplicationStatusHistoryRepository extends JpaRepository<JobApplicationStatusHistory,Long> {
    @Query("SELECT h FROM JobApplicationStatusHistory h " +
            "WHERE h.jobApplication.id = :applicationId " +
            "AND h.status = :status " +
            "AND h.changedAt >= :startDate")
    Optional<JobApplicationStatusHistory> findRecentStatus(
            @Param("applicationId") Long applicationId,
            @Param("status") ApplicationStatus status,
            @Param("startDate") LocalDateTime startDate);
}
