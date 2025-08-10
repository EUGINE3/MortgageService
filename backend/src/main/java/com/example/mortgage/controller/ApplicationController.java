package com.example.mortgage.controller;

import com.example.mortgage.dto.ApplicationDto;
import com.example.mortgage.service.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/applications")
public class ApplicationController {
    private final ApplicationService svc;

    public ApplicationController(ApplicationService svc) { this.svc = svc; }

    @PostMapping
    public ResponseEntity<ApplicationDto> create(@Valid @RequestBody ApplicationDto dto) {
        ApplicationDto created = svc.create(dto);
        return ResponseEntity.status(201).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApplicationDto> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(svc.getById(id));
    }

    // other endpoints (list, decision) omitted in skeleton
}
