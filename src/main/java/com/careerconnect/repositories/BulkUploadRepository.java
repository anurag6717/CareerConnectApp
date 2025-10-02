package com.careerconnect.repositories;

import com.careerconnect.entities.BulkUpload;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BulkUploadRepository extends JpaRepository<BulkUpload, Long> {
    Page<BulkUpload> findAllByOrderByUploadedAtDesc(Pageable pageable);
}