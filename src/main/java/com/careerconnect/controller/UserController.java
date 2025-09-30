package com.careerconnect.controller;

import com.careerconnect.dto.CreateUserDto;
import com.careerconnect.dto.UserResponseDto;
import com.careerconnect.exception.ApiResponse;
import com.careerconnect.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;


@RestController
@RequestMapping("/users")
public class UserController {
    @Autowired
    private UserService userService;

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

    @PutMapping
    public ResponseEntity<ApiResponse<UserResponseDto>> update(@Valid @RequestBody CreateUserDto createUserDto) {
        UserResponseDto update = userService.update(createUserDto);
        ApiResponse<UserResponseDto> apiResponse = new ApiResponse<>(update);
        return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/recruiters")
    public ResponseEntity<ApiResponse<List<UserResponseDto>>> getAllRecruiters(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<UserResponseDto> allRecruitersPage = userService.getAllRecruiters(pageable);

        List<UserResponseDto> allRecruiters = allRecruitersPage.getContent();

        ApiResponse<List<UserResponseDto>> apiResponse = new ApiResponse<>(allRecruiters);
        return ResponseEntity.ok(apiResponse);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Object>> deleteCandidate(@PathVariable Long id) {
        userService.delete(id);
        ApiResponse<Object> response = new ApiResponse<>( "User deleted successfully");
        return ResponseEntity.ok(response);
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse<Object>> deleteUser() {
        userService.delete();
        ApiResponse<Object> response = new ApiResponse<>( "User deleted successfully");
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
    @GetMapping("/candidates")
    public ResponseEntity<ApiResponse<List<UserResponseDto>>> getAllCandidates(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<UserResponseDto> allRecruitersPage = userService.getAllCandidates(pageable);

        List<UserResponseDto> allRecruiters = allRecruitersPage.getContent();

        ApiResponse<List<UserResponseDto>> apiResponse = new ApiResponse<>(allRecruiters);
        return ResponseEntity.ok(apiResponse);
    }

}

