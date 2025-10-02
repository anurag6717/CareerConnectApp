package com.careerconnect.service;

import com.careerconnect.dto.BulkUploadResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface BulkUploadService {
    BulkUploadResponseDto uploadRecruiters(MultipartFile file);

    Page<BulkUploadResponseDto> getAllUploads(Pageable pageable);

    byte[] downloadUploadFile(Long uploadId);


}
