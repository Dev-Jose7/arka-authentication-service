package com.arka.authentication_service.security.exception.handler;

import com.arka.authentication_service.dto.error.ErrorResponseDTO;
import com.arka.authentication_service.security.exception.*;
import com.arka.authentication_service.util.ErrorResponseUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
@Slf4j
@Order(1)
public class SecurityExceptionHandler {

    @ExceptionHandler(EmailSendException.class)
    public ResponseEntity<ErrorResponseDTO> emailSendHandler(EmailSendException ex,
                                                             HttpServletRequest request){
        return ErrorResponseUtil.buildErrorResponse(ex, HttpStatus.CONFLICT, request.getRequestURI());
    }

    @ExceptionHandler(EmailAlreadyVerifiedException.class)
    public ResponseEntity<ErrorResponseDTO> emailAlreadyVerifiedHandler(EmailAlreadyVerifiedException ex,
                                                                        HttpServletRequest request){
        return ErrorResponseUtil.buildErrorResponse(ex, HttpStatus.CONFLICT, request.getRequestURI());
    }

    @ExceptionHandler(EmailNotVerifiedException.class)
    public ResponseEntity<ErrorResponseDTO> emailNotVerifiedHandler(EmailNotVerifiedException ex,
                                                                    HttpServletRequest request){
        return ErrorResponseUtil.buildErrorResponse(ex, HttpStatus.UNAUTHORIZED, request.getRequestURI());
    }

    @ExceptionHandler(EmailAlreadySentException.class)
    public ResponseEntity<ErrorResponseDTO> emailAlreadySentException(EmailAlreadySentException ex,
                                                                      HttpServletRequest request) {
        return ErrorResponseUtil.buildErrorResponse(ex, HttpStatus.CONFLICT, request.getRequestURI());
    }

    @ExceptionHandler(TooManyRequestsException.class)
    public ResponseEntity<ErrorResponseDTO> tooManyRequestsHandler(TooManyRequestsException ex,
                                                                   HttpServletRequest request){
        return ErrorResponseUtil.buildErrorResponse(ex, HttpStatus.TOO_MANY_REQUESTS, request.getRequestURI());
    }
}
