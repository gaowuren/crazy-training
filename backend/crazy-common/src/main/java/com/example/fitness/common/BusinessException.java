package com.example.fitness.common;

/**
 * 可预期的业务错误，由 {@link GlobalExceptionHandler} 转为 ApiResponse（code=1）。
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
