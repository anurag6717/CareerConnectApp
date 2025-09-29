package com.careerconnect.config;

import com.careerconnect.dto.ApiLoggerDTO;
import com.careerconnect.service.ApiLoggerService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
public class ApiLoggerFilter extends OncePerRequestFilter {

    @Autowired
    private ApiLoggerService logStoreService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        ContentCachingRequestWrapper wrapper = new ContentCachingRequestWrapper(request);

        filterChain.doFilter(wrapper, response);

        byte[] buf = wrapper.getContentAsByteArray();

        String requestBody = new String(buf, StandardCharsets.UTF_8);

        ApiLoggerDTO logger = new ApiLoggerDTO();
        logger.setBody(requestBody);
        logger.setIpAddress(wrapper.getRemoteAddr());
        logger.setMethod(wrapper.getMethod());
        logger.setUrl(wrapper.getRequestURI());

        logStoreService.createApiLog(logger);
    }
}

