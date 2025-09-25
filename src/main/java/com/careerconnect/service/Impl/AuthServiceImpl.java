package com.careerconnect.service.Impl;

import com.careerconnect.dto.CreateUserDto;
import com.careerconnect.dto.LoginResponseDto;
import com.careerconnect.dto.UserResponseDto;
import com.careerconnect.entities.User;
import com.careerconnect.repositories.RoleRepository;
import com.careerconnect.repositories.UserRepository;
import com.careerconnect.security.jwt.JwtUtils;
import com.careerconnect.security.services.TokenStoreService;
import com.careerconnect.service.AuthService;
import com.careerconnect.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;


@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final JwtUtils jwtService;
    private final ModelMapper modelMapper;
    private final UserService userService;


    public LoginResponseDto signUp(CreateUserDto createUserDto) {
        UserResponseDto userResponseDto = userService.create(createUserDto);
        User map = modelMapper.map(userResponseDto, User.class);

        String accessToken = jwtService.generateAccessToken(map);
        String refreshToken = jwtService.generateRefreshToken(map);

        LoginResponseDto loginResponseDto = new LoginResponseDto();
        loginResponseDto.setRefreshToken(refreshToken);
        loginResponseDto.setAccessToken(accessToken);
        loginResponseDto.setEmail(userResponseDto.getEmail());
        loginResponseDto.setFirstName(userResponseDto.getFirstName());
        loginResponseDto.setLastName(userResponseDto.getLastName());
        loginResponseDto.setRole(userResponseDto.getUserRoles());
        return loginResponseDto;
    }

}


