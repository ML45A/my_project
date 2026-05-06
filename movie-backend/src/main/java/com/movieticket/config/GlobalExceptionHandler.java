package com.movieticket.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    public Map<String, Object> handleException(Exception e) {
        log.error("服务器内部错误", e);
        return Map.of(
            "success", false,
            "message", "服务器内部错误，请稍后重试"
        );
    }

    @ExceptionHandler(org.springframework.http.converter.HttpMessageNotReadableException.class)
    public Map<String, Object> handleHttpMessageNotReadable(Exception e) {
        return Map.of(
            "success", false,
            "message", "参数格式错误"
        );
    }
}