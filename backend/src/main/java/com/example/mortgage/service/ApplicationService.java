package com.example.mortgage.service;

import com.example.mortgage.dto.ApplicationDto;
import com.example.mortgage.repository.ApplicationRepository;
import com.example.mortgage.domain.ApplicationEntity;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class ApplicationService {
    private final ApplicationRepository repo;

    public ApplicationService(ApplicationRepository repo) { this.repo = repo; }

    public ApplicationDto create(ApplicationDto dto) {
        ApplicationEntity e = new ApplicationEntity();
        e.setId(UUID.randomUUID());
        e.setNationalId(dto.nationalId);
        e.setStatus("SUBMITTED");
        e.setCreatedAt(OffsetDateTime.now());
        repo.save(e);
        ApplicationDto out = new ApplicationDto();
        out.id = e.getId();
        out.nationalId = e.getNationalId();
        out.status = e.getStatus();
        out.createdAt = e.getCreatedAt();
        return out;
    }

    public ApplicationDto getById(UUID id) {
        ApplicationEntity e = repo.findById(id).orElseThrow(() -> new RuntimeException("not found"));
        ApplicationDto out = new ApplicationDto();
        out.id = e.getId();
        out.nationalId = e.getNationalId();
        out.status = e.getStatus();
        out.createdAt = e.getCreatedAt();
        return out;
    }
}
