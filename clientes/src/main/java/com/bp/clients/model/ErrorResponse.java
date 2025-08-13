package com.bp.clients.model;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.Map;

@Value
@Builder
public class ErrorResponse {
    Instant timestamp;
    int status;
    String error;
    String code;
    String message;
    String path;
    Map<String, Object> details;
}
