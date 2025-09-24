package com.careerconnect.service;

import com.careerconnect.dto.ApiLoggerDTO;
import com.careerconnect.dto.ErrorLoggerDto;


public interface ApiLoggerService {
    void createApiLog(ApiLoggerDTO apiLoggerDTO);
    void createErrorLog(ErrorLoggerDto errorLoggerDto);
}
