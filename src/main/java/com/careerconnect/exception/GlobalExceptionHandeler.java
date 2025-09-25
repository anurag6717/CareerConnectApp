package com.careerconnect.exception;
import com.careerconnect.dto.ErrorLoggerDto;
import com.careerconnect.enums.HttpMethodEnum;
import com.careerconnect.service.ApiLoggerService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandeler {

private final ApiLoggerService apiLoggerService;

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleException(Exception exception, HttpServletRequest request) {

        ErrorLoggerDto errorLoggerDto = new ErrorLoggerDto();
        errorLoggerDto.setUrl(request.getRequestURI());
        errorLoggerDto.setMethod(Enum.valueOf(HttpMethodEnum.class, request.getMethod()));
        errorLoggerDto.setMessage(exception.getMessage());

        errorLoggerDto.setBody(null);
        apiLoggerService.createErrorLog(errorLoggerDto);
        return  new ResponseEntity<>(ApiResponse.error(null, exception.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
    }
    private ResponseEntity<ApiResponse<?>> buildErrorResponseEntity(ApiError apiError) {
        return new ResponseEntity<>(new ApiResponse<>(apiError), apiError.getStatus());
    }
}
