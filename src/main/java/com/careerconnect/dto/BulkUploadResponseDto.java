package com.careerconnect.dto;

import com.careerconnect.enums.UploadStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class BulkUploadResponseDto {
    private Long id;
    private String fileName;
    private String originalFileName;
    private Integer totalRecords;
    private Integer successCount;
    private Integer errorCount;
    private String errorDetails;
    private UploadStatus status;
    private LocalDateTime uploadedAt;
    private Long uploadedById;
}
