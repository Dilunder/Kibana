package org.example.module;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LogEventsTests {
    private final String id;
    private final String level;
    private final String message;
}
