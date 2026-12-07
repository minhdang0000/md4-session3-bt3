package com.example.api.exception;

import com.example.api.model.dto.ApiResponseError;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponseError> handleValidationException(MethodArgumentNotValidException ex){
        String errorMessage = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error-> error.getField() + " : " + error.getDefaultMessage())
                .collect(Collectors.joining(" ; "));
        ApiResponseError responseError = ApiResponseError.builder()
                .timestamp(LocalDateTime.now())
                .message(errorMessage)
                .status(HttpStatus.BAD_REQUEST.value())
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .message(errorMessage)
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseError);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponseError> handleResourceNotFoundException(ResourceNotFoundException ex){
        HttpStatus status = HttpStatus.NOT_FOUND;
        ApiResponseError responseError = ApiResponseError.builder()
                .timestamp(LocalDateTime.now())
                .message(ex.getMessage())
                .status(status.value())
                .error(status.getReasonPhrase())
                .build();
        return ResponseEntity.status(status).body(responseError);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponseError> handleException(Exception ex){
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        ApiResponseError responseError = ApiResponseError.builder()
                .timestamp(LocalDateTime.now())
                .message(ex.getMessage())
                .status(status.value())
                .error(status.getReasonPhrase())
                .build();
        return ResponseEntity.status(status).body(responseError);
    }
}
