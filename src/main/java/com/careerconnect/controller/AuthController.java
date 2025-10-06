package com.careerconnect.controller;


import com.careerconnect.dto.*;
import com.careerconnect.exception.ApiResponse;
import com.careerconnect.security.jwt.JwtUtils;
import com.careerconnect.security.services.TokenStoreService;
import com.careerconnect.security.services.UserDetailsImpl;
import com.careerconnect.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final TokenStoreService tokenStoreService;
    private final JwtUtils jwtUtils;

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<LoginResponseDto>> signup(
            @RequestBody @Valid CreateUserDto createUserDto) {

        LoginResponseDto loginResponseDto = authService.signUp(createUserDto);
        ApiResponse<LoginResponseDto> apiResponse = new ApiResponse<>(loginResponseDto);
        return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponseDto>> logIn(@RequestBody LoginRequestDto logInDto, HttpServletRequest request, HttpServletResponse response) {

        LoginResponseDto loginResponseDto = authService.login(logInDto);
        ApiResponse<LoginResponseDto> apiResponse = new ApiResponse<>(loginResponseDto);
        return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
    }
    @PostMapping("/token")
    public ResponseEntity<ApiResponse<Map<String, String>>> refreshAccessToken(@RequestBody RefreshTokenDto refreshTokenDto) {
        Map<String, String> tokenResponse = authService.refreshAccessToken(refreshTokenDto.getToken());

        ApiResponse<Map<String, String>> apiResponse = new ApiResponse<>(tokenResponse);
        return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
    }

    @PostMapping("/generate-otp")
    public ResponseEntity<ApiResponse<Object>> generateOtp(@Valid @RequestBody EmailDto emailDto) throws Exception {
        authService.generateOtp(emailDto.getEmail());

        ApiResponse<Object> response = new ApiResponse<>("OTP sent to user successfully");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse<Object>> verifyOtp(@Valid @RequestBody VerifyOTP verifyOTP) {
        authService.verifyOtp(verifyOTP);

        ApiResponse<Object> response = new ApiResponse<>("Password updated successfully");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            UserDetailsImpl loggedInUser = (UserDetailsImpl) SecurityContextHolder.getContext()
                    .getAuthentication().getPrincipal();
            String loggedInUserId = loggedInUser.getId().toString();
            tokenStoreService.removeAllTokens(loggedInUserId);
        }
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }

}
