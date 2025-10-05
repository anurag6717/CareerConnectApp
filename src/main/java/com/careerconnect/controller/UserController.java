package com.careerconnect.controller;

import com.careerconnect.dto.ApplicationStatusDto;
import com.careerconnect.dto.JobApplicationResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import com.careerconnect.dto.CreateUserDto;
import com.careerconnect.dto.UserResponseDto;
import com.careerconnect.exception.ApiResponse;
import com.careerconnect.service.ExportService;
import com.careerconnect.service.UserService;
import jakarta.validation.Valid;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final  ExportService exportService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/recruiters")
    public ResponseEntity<ApiResponse<UserResponseDto>> addRecruiter(
            @RequestBody @Valid CreateUserDto registrationDto) {

        UserResponseDto userResponseDto = userService.create(registrationDto);
        ApiResponse<UserResponseDto> apiResponse = new ApiResponse<>(userResponseDto);
        return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
    }

    @PostMapping("/{userId}/profile-picture")
    public ResponseEntity<ApiResponse<String>> uploadProfilePicture(
            @PathVariable Long userId,
            @RequestPart("file") MultipartFile file) throws IOException {

        String fileName = userService.uploadProfilePicture(file, userId);
        ApiResponse<String> response = new ApiResponse<>(fileName);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/profile-picture/{userId}")
        public ResponseEntity<Resource> getProfilePictureById(@PathVariable Long userId) throws Exception {
            Resource resource = userService.getProfilePicture(userId);
            String contentType = Files.probeContentType(resource.getFile().toPath());

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType != null ? contentType : "application/octet-stream"))
                    .body(resource);
        }

    @PutMapping
    public ResponseEntity<ApiResponse<UserResponseDto>> update(@Valid @RequestBody CreateUserDto createUserDto) {
        UserResponseDto update = userService.update(createUserDto);
        ApiResponse<UserResponseDto> apiResponse = new ApiResponse<>(update);
        return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Object>> deleteCandidate(@PathVariable Long id) {
        userService.delete(id);
        ApiResponse<Object> response = new ApiResponse<>("User deleted successfully");
        return ResponseEntity.ok(response);
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse<Object>> deleteUser() {
        userService.delete();
        ApiResponse<Object> response = new ApiResponse<>("User deleted successfully");
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/recruiters/{id}")
    public ResponseEntity<ApiResponse<UserResponseDto>> updateRecruiter(@PathVariable Long id,
                                                                        @Valid @RequestBody CreateUserDto registrationDto) {
        UserResponseDto userResponseDto = userService.updateById(id, registrationDto);
        ApiResponse<UserResponseDto> apiResponse = new ApiResponse<>(userResponseDto);
        return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping()
    public ResponseEntity<ApiResponse<List<UserResponseDto>>> getUsersByType(
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() :
                Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        List<UserResponseDto> users;

        if ("recruiter".equalsIgnoreCase(type)) {
            users = userService.getAllRecruiters(pageable).getContent();
        } else if ("candidate".equalsIgnoreCase(type)) {
            users = userService.getAllCandidates(pageable).getContent();
        } else {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Invalid type. Please use 'recruiter' or 'candidate'.", HttpStatus.BAD_REQUEST));
        }

        ApiResponse<List<UserResponseDto>> apiResponse = new ApiResponse<>(users);
        return ResponseEntity.ok(apiResponse);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/export/candidates")
    public ResponseEntity<ByteArrayResource> exportCandidates() {
        ByteArrayOutputStream outputStream = exportService.exportCandidatesToExcel();
        ByteArrayResource resource = new ByteArrayResource(outputStream.toByteArray());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=candidates.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(outputStream.size())
                .body(resource);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/export/recruiters")
    public ResponseEntity<ByteArrayResource> exportRecruiters() {
        ByteArrayOutputStream outputStream = exportService.exportRecruitersToExcel();
        ByteArrayResource resource = new ByteArrayResource(outputStream.toByteArray());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=recruiters.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(outputStream.size())
                .body(resource);
    }

}

