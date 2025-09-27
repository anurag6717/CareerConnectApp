package com.careerconnect.service;

import com.careerconnect.dto.CreateUserDto;
import com.careerconnect.dto.LoginRequestDto;
import com.careerconnect.dto.LoginResponseDto;
import com.careerconnect.dto.VerifyOTP;

import java.util.Map;

public interface AuthService {

    LoginResponseDto signUp(CreateUserDto createUserDto);
    LoginResponseDto login(LoginRequestDto loginRequestDto);
     Map<String, String> refreshAccessToken(String refreshToken);
    void generateOtp(String email);
    void verifyOtp(VerifyOTP verifyOTP);
}
