package com.bp.accounts.model;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.Map;

@Value
@Builder
public class ErrorResponse {
    Instant timestamp;
    int status;
    String error;      // razon HTTP (ej. "Bad Request")
    String code;       // código interno (ej. NOT_FOUND)
    String message;    // mensaje de negocio
    String path;       // request path
    Map<String, Object> details; // data extra
}