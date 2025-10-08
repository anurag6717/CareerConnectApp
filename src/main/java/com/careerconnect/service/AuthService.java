package com.careerconnect.service;

import com.careerconnect.dto.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

public interface AuthService {

    LoginResponseDto signUp(CreateUserDto createUserDto) ;
    LoginResponseDto login(LoginRequestDto loginRequestDto);
     Map<String, String> refreshAccessToken(String refreshToken);
    void generateOtp(String email);
    void verifyOtp(VerifyOTP verifyOTP);
}
