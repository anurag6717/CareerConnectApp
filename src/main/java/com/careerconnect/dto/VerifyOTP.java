package com.careerconnect.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VerifyOTP {
    @NotBlank(message = "User email cannot be blank")
    @Email(message = "User email should be a valid email")
    private String email;

    @NotNull(message = "otp is required")
    private Integer otp;


    @NotBlank(message = "Password cannot be blank")
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*[0-9])(?=.*[!@#$%^&*]).{8,}$", message = "Invalid password")
    private String password;
}
