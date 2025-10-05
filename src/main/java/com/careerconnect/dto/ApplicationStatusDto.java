package com.careerconnect.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApplicationStatusDto {

    @NotBlank(message = "Status is required")
    @Pattern(regexp = "ACCEPTED|REJECTED|REVIEWED", message = "Status must be either SHORTLISTED or REJECTED")
    private String status;
}

