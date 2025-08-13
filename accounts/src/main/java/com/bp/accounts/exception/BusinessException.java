package com.bp.accounts.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.Map;

@Getter
public class BusinessException extends RuntimeException {

    private final HttpStatus status;
    private final String code;                // código interno (ej. ACC-001)
    private final Map<String, Object> data;   // detalles opcionales

    public BusinessException(HttpStatus status, String message) {
        this(status, null, message, null, null);
    }

    public BusinessException(HttpStatus status, String code, String message) {
        this(status, code, message, null, null);
    }

    public BusinessException(HttpStatus status, String code, String message, Map<String, Object> data) {
        this(status, code, message, data, null);
    }

    public BusinessException(HttpStatus status, String code, String message, Map<String, Object> data, Throwable cause) {
        super(message, cause);
        this.status = status != null ? status : HttpStatus.INTERNAL_SERVER_ERROR;
        this.code = code;
        this.data = data;
    }

    public static BusinessException badRequest(String msg) {
        return new BusinessException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", msg);
    }
    public static BusinessException notFound(String msg) {
        return new BusinessException(HttpStatus.NOT_FOUND, "NOT_FOUND", msg);
    }
    public static BusinessException conflict(String msg) {
        return new BusinessException(HttpStatus.CONFLICT, "CONFLICT", msg);
    }
    public static BusinessException unauthorized(String msg) {
        return new BusinessException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", msg);
    }
    public static BusinessException forbidden(String msg) {
        return new BusinessException(HttpStatus.FORBIDDEN, "FORBIDDEN", msg);
    }
    public static BusinessException unprocessable(String msg) {
        return new BusinessException(HttpStatus.UNPROCESSABLE_ENTITY, "UNPROCESSABLE", msg);
    }
    public static BusinessException tooManyRequests(String msg) {
        return new BusinessException(HttpStatus.TOO_MANY_REQUESTS, "RATE_LIMIT", msg);
    }
    public static BusinessException serviceUnavailable(String msg) {
        return new BusinessException(HttpStatus.SERVICE_UNAVAILABLE, "SERVICE_UNAVAILABLE", msg);
    }
}
