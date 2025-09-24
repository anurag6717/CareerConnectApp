package com.careerconnect.service.Impl;

import com.careerconnect.dto.ApiLoggerDTO;
import com.careerconnect.dto.ErrorLoggerDto;
import com.careerconnect.entities.ApiLogger;
import com.careerconnect.entities.ErrorLogger;
import com.careerconnect.repositories.ApiLoggerRepository;
import com.careerconnect.repositories.ErrorLoggerRepository;
import com.careerconnect.service.ApiLoggerService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ApiLoggerServiceImpl implements ApiLoggerService {
    @Autowired
    ModelMapper mapper;

    @Autowired
    ErrorLoggerRepository errorLoggerRepository;
    @Autowired
    ApiLoggerRepository apiLoggerRepository;

    @Value("${logging.api-logger-enabled:true}")
    private Boolean apiLoggerEnabled;
    public  void createApiLog(ApiLoggerDTO apiLoggerDTO){
        if(!apiLoggerEnabled)return;
        ApiLogger map = mapper.map(apiLoggerDTO, ApiLogger.class);
        apiLoggerRepository.save(map);
    }

    public void createErrorLog(ErrorLoggerDto errorLoggerDto) {
        ErrorLogger errorLogger = mapper.map(errorLoggerDto, ErrorLogger.class);
        errorLoggerRepository.save(errorLogger);
    }
}
