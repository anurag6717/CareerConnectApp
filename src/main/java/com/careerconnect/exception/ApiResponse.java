package com.careerconnect.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Data
public class ApiResponse<T> {
    @JsonFormat(pattern = "hh:mm:ss dd-MM-yyyy")
    private LocalDateTime timestamp;
    private T data;
    private ApiError error;

    public ApiResponse() {
        this.timestamp = LocalDateTime.now();
    }
    public ApiResponse(T data) {
        this();
        this.data = data;
    }

    public ApiResponse(ApiError error) {
        this();
        this.error = error;
    }
    public static <T> ApiResponse<T> error(T data, String message, HttpStatus status) {
        ApiError apiError = ApiError.builder()
                .status(status)
                .message(message)
                .build();
        return new ApiResponse<>(apiError);
    }

    public static <T> ApiResponse<T> error(T data, String message) {
        ApiError apiError = ApiError.builder()
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .message(message)
                .build();
        return new ApiResponse<>(apiError);
    }


}
