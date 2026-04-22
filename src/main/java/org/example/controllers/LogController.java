package org.example.controllers;

import org.example.Services.EllasticSearchService;
import org.example.module.LogEvent;
import org.example.module.LogRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/logs")
public class LogController {
    private final EllasticSearchService ellasticSearchService;

    public LogController(EllasticSearchService ellasticSearchService) {
        this.ellasticSearchService = ellasticSearchService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LogEvent create(@RequestBody LogRequest request) {
        if (request.getMessage() == null || request.getMessage().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "message is required");
        }
        return ellasticSearchService.save(request);
    }

    @GetMapping("/{id}")
    public LogEvent getById(@PathVariable String id) {
        return ellasticSearchService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "log event not found"));
    }

    @GetMapping
    public List<LogEvent> getAll(@RequestParam(required = false) Integer limit) {
        return ellasticSearchService.findAll(limit);
    }
}
