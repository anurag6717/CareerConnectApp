package com.careerconnect.interceptors;

import com.careerconnect.dto.ApiLoggerDTO;
import com.careerconnect.service.ApiLoggerService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class ApiLoggerInterceptor implements HandlerInterceptor {
    @Autowired
    ApiLoggerService apiLoggerService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        ApiLoggerDTO apiLoggerDTO= new ApiLoggerDTO();
        apiLoggerDTO.setUrl(request.getRequestURI());
        apiLoggerDTO.setMethod(request.getMethod());
        apiLoggerDTO.setIpAddress(request.getRemoteAddr());
        apiLoggerService.createApiLog(apiLoggerDTO);
        return  true;
    }
}