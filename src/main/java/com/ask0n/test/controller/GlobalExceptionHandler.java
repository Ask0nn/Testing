package com.ask0n.test.controller;

import com.ask0n.test.dto.ApiError;
import com.ask0n.test.exception.InsufficientFundsException;
import com.ask0n.test.exception.WalletNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;


@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(WalletNotFoundException.class)
    public ResponseEntity<ApiError> handleWalletNotFoundException(WalletNotFoundException e, HttpServletRequest request) {
        return buildError(HttpStatus.NOT_FOUND, "Wallet not found", e.getMessage(), request);
    }

    @ExceptionHandler(InsufficientFundsException.class)
    public ResponseEntity<ApiError> handleInsufficientFundsException(InsufficientFundsException e, HttpServletRequest request) {
        return buildError(HttpStatus.CONFLICT, "Insufficient funds", e.getMessage(), request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleHttpMessageNotReadableException(HttpMessageNotReadableException e, HttpServletRequest request) {
        return buildError(HttpStatus.BAD_REQUEST, "Invalid JSON", "Malformed request body", request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleMethodArgumentNotValidException(MethodArgumentNotValidException e, HttpServletRequest request) {
        return buildError(HttpStatus.BAD_REQUEST, "Invalid arguments", e.getMessage(), request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleException(Exception e, HttpServletRequest request) {
        logger.error("Error", e);
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, "ERROR", e.getMessage(), request);
    }

    private ResponseEntity<ApiError> buildError(HttpStatus status, String error, String message, HttpServletRequest request) {
        ApiError apiError = new ApiError(status.value(), error, message, request.getRequestURI(), LocalDateTime.now());
        return ResponseEntity.status(status).body(apiError);
    }
}
