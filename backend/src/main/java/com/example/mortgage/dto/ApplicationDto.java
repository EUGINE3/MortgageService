package com.example.mortgage.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public class ApplicationDto {
    public UUID id;
    public String nationalId;
    public String status;
    public OffsetDateTime createdAt;
}
