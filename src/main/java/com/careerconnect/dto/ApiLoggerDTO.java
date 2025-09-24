package com.careerconnect.dto;

import lombok.Data;

@Data
public class ApiLoggerDTO {
    private String url;
    private String method;
    private  String body;
    private String ipAddress;
}
