package org.example.module;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogRequest {
    private String level;
    private String message;
    private String service;
    private String logger;
    private Instant timestamp;
    private Map<String, Object> metadata;
}
