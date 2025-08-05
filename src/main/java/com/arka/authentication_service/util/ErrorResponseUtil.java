package com.arka.authentication_service.util;

import com.arka.authentication_service.dto.error.ErrorResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;

public class ErrorResponseUtil {

    public static ResponseEntity<ErrorResponseDTO> buildErrorResponse(Exception ex,
                                                                      HttpStatus status,
                                                                      String path) {

        String message = ex.getMessage() != null ? ex.getMessage() : "Unexpected error";

        ErrorResponseDTO response = new ErrorResponseDTO(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                path
        );

        return new ResponseEntity<>(response, status);
    }
}
