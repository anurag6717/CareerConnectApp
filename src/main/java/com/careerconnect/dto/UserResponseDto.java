package com.careerconnect.dto;

import lombok.Data;

import java.util.List;

@Data
public class UserResponseDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String mobileNo;
    private List<RoleResponseDto> userRoles;
    private String profilePicture;
}
