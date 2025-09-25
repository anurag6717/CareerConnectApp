package com.careerconnect.dto;


import com.careerconnect.enums.HttpMethodEnum;
import lombok.Data;

@Data
public class ErrorLoggerDto {
    private String url;
    private HttpMethodEnum method;
    private String message;
    private String body;
}
