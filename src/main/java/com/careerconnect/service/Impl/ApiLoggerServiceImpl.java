package com.careerconnect.service.Impl;

import com.careerconnect.dto.ApiLoggerDTO;
import com.careerconnect.dto.ErrorLoggerDto;
import com.careerconnect.entities.ApiLogger;
import com.careerconnect.entities.ErrorLogger;
import com.careerconnect.repositories.ApiLoggerRepository;
import com.careerconnect.repositories.ErrorLoggerRepository;
import com.careerconnect.service.ApiLoggerService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class ApiLoggerServiceImpl implements ApiLoggerService {


    private final ModelMapper mapper;
    private final ErrorLoggerRepository errorLoggerRepository;
    private final ApiLoggerRepository apiLoggerRepository;

    @Value("${logging.api-logger-enabled:true}")
    private Boolean apiLoggerEnabled;

    private static final String[] SENSITIVE_KEYS = {
            "password", "otp", "token", "email", "accessToken", "refreshToken"
    };

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void createApiLog(ApiLoggerDTO apiLoggerDTO) {
        if (!apiLoggerEnabled) return;
        String sanitizedBody = sanitizeBody(apiLoggerDTO.getBody());
        apiLoggerDTO.setBody(sanitizedBody);

        ApiLogger entity = mapper.map(apiLoggerDTO, ApiLogger.class);
        apiLoggerRepository.save(entity);
    }

    @Override
    public void createErrorLog(ErrorLoggerDto errorLoggerDto) {
        String sanitizedBody = sanitizeBody(errorLoggerDto.getBody());
        errorLoggerDto.setBody(sanitizedBody);

        ErrorLogger entity = mapper.map(errorLoggerDto, ErrorLogger.class);
        errorLoggerRepository.save(entity);
    }

    private String sanitizeBody(Object body) {
        if (body == null) return null;

        try {

            String jsonString = (body instanceof String) ? (String) body : objectMapper.writeValueAsString(body);

            Map<String, Object> map = objectMapper.readValue(jsonString, Map.class);

            for (String key : SENSITIVE_KEYS) {
                if (map.containsKey(key)) {
                    map.put(key, "****");
                }
            }
            return objectMapper.writeValueAsString(map);

        } catch (JsonProcessingException e) {
            return "***MASKED***";
        }
    }
}
