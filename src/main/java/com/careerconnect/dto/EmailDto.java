package com.careerconnect.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmailDto {
    @NotNull(message = "Email is required")
    private String email;
}