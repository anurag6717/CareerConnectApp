package com.careerconnect.controller;


import com.careerconnect.dto.CreateUserDto;
import com.careerconnect.dto.LoginResponseDto;
import com.careerconnect.exception.ApiResponse;
import com.careerconnect.security.services.TokenStoreService;
import com.careerconnect.security.services.UserDetailsServiceImpl;
import com.careerconnect.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {
    @Autowired
    UserDetailsServiceImpl userService;
    @Autowired
    AuthService authService;
    @Autowired
    TokenStoreService tokenStoreService;

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<LoginResponseDto>> signup(@Valid @RequestBody CreateUserDto createUserDto) {
        LoginResponseDto login = authService.signUp(createUserDto);
        ApiResponse<LoginResponseDto> apiResponse = new ApiResponse<>(login);
        return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
    }
}
