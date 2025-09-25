package com.careerconnect.service;

import com.careerconnect.dto.CreateUserDto;
import com.careerconnect.dto.UserResponseDto;

public interface UserService {
    UserResponseDto create(CreateUserDto createUserDto);
}
