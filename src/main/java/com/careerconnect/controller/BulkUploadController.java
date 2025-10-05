package com.careerconnect.controller;

import com.careerconnect.dto.BulkUploadResponseDto;
import com.careerconnect.exception.ApiResponse;
import com.careerconnect.service.BulkUploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/bulk-upload")
@RequiredArgsConstructor
public class BulkUploadController {
    private final BulkUploadService bulkUploadService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("uploads/{id}/download")
    public ResponseEntity<ByteArrayResource> downloadBulkUploadFile(@PathVariable Long id) {
        byte[] fileData = bulkUploadService.downloadUploadFile(id);
        ByteArrayResource resource = new ByteArrayResource(fileData);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=upload_file.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(fileData.length)
                .body(resource);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/upload/recruiters")
    public ResponseEntity<ApiResponse<BulkUploadResponseDto>> bulkUploadRecruiters(
            @RequestParam("file") MultipartFile file) {

        BulkUploadResponseDto response = bulkUploadService.uploadRecruiters(file);

        ApiResponse<BulkUploadResponseDto> apiResponse =new ApiResponse<>(response);

        return ResponseEntity.ok(apiResponse);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/uploads")
    public ResponseEntity<ApiResponse<List<BulkUploadResponseDto>>> getBulkUploads(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<BulkUploadResponseDto> uploads = bulkUploadService.getAllUploads(pageable);

        // Extract only the data (list)
        List<BulkUploadResponseDto> uploadList = uploads.getContent();

        ApiResponse<List<BulkUploadResponseDto>> apiResponse = new ApiResponse<>(uploadList);

        return ResponseEntity.ok(apiResponse);
    }

}
