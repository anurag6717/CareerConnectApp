package com.careerconnect.controller;

import com.careerconnect.dto.CreateUserDto;
import com.careerconnect.dto.UserResponseDto;
import com.careerconnect.exception.ApiResponse;
import com.careerconnect.service.UserService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/users")
public class UserController {
    @Autowired
    private UserService userService;

    @PostMapping("/recruiters")
    public ResponseEntity<ApiResponse<UserResponseDto>> addRecruiter(@Valid @RequestBody CreateUserDto registrationDto) {
        UserResponseDto userResponseDto = userService.create(registrationDto);
        ApiResponse<UserResponseDto> apiResponse = new ApiResponse<>(userResponseDto);
        return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
    }
}
