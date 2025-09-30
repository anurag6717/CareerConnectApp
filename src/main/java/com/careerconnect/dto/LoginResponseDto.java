package com.careerconnect.dto;

import lombok.Data;

import java.util.List;

@Data
public class LoginResponseDto {
    private String refreshToken;
    private String accessToken;
    private String email;
    private String firstName;
    private String lastName;
    private List<RoleResponseDto> role;

}