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
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ApiLoggerServiceImpl implements ApiLoggerService {

    @Autowired
    private ModelMapper mapper;

    @Autowired
    private ErrorLoggerRepository errorLoggerRepository;

    @Autowired
    private ApiLoggerRepository apiLoggerRepository;

    @Value("${logging.api-logger-enabled:true}")
    private Boolean apiLoggerEnabled;

    private static final String[] SENSITIVE_KEYS = {
            "password", "otp", "token", "email", "accessToken", "refreshToken"
    };

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void createApiLog(ApiLoggerDTO apiLoggerDTO) {
        if (!apiLoggerEnabled) return;

        // Sanitize request body before saving
        String sanitizedBody = sanitizeBody(apiLoggerDTO.getBody());
        apiLoggerDTO.setBody(sanitizedBody);

        ApiLogger entity = mapper.map(apiLoggerDTO, ApiLogger.class);
        apiLoggerRepository.save(entity);
    }

    @Override
    public void createErrorLog(ErrorLoggerDto errorLoggerDto) {
        // Sanitize any sensitive data before saving errors
        String sanitizedBody = sanitizeBody(errorLoggerDto.getBody());
        errorLoggerDto.setBody(sanitizedBody);

        ErrorLogger entity = mapper.map(errorLoggerDto, ErrorLogger.class);
        errorLoggerRepository.save(entity);
    }

    /**
     * Sanitize sensitive fields in the request body
     */
    private String sanitizeBody(Object body) {
        if (body == null) return null;

        try {
            // Convert to JSON string
            String jsonString = (body instanceof String) ? (String) body : objectMapper.writeValueAsString(body);

            // Try parsing as map
            Map<String, Object> map = objectMapper.readValue(jsonString, Map.class);

            // Mask sensitive fields
            for (String key : SENSITIVE_KEYS) {
                if (map.containsKey(key)) {
                    map.put(key, "****");
                }
            }

            return objectMapper.writeValueAsString(map);

        } catch (JsonProcessingException e) {
            // If not JSON or parse fails, just return masked body
            return "***MASKED***";
        }
    }
}
