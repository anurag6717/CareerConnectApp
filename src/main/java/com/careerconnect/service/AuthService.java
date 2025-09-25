package com.careerconnect.service;

import com.careerconnect.dto.CreateUserDto;
import com.careerconnect.dto.LoginResponseDto;

public interface AuthService {

    LoginResponseDto signUp(CreateUserDto createUserDto);
}
