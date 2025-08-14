package com.example.mortgage.applications.controller;

import com.example.mortgage.applications.dto.ApplicationDto;
import com.example.mortgage.shared.common.enums.ApplicationStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@Testcontainers
@ActiveProfiles("test")
@Transactional
class ApplicationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = "APPLICANT")
    void createApplication_ShouldReturn201_WhenValidInput() throws Exception {
        // Given
        ApplicationDto applicationDto = new ApplicationDto();
        applicationDto.nationalId = "123456789";
        applicationDto.firstName = "John";
        applicationDto.lastName = "Doe";
        applicationDto.email = "john.doe@example.com";
        applicationDto.phoneNumber = "1234567890";
        applicationDto.loanAmount = new BigDecimal("100000");
        applicationDto.loanPurpose = "Home purchase";
        applicationDto.propertyAddress = "123 Main St";
        applicationDto.propertyValue = new BigDecimal("200000");

        // When & Then
        mockMvc.perform(post("/api/v1/applications")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(applicationDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nationalId").value("123456789"))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"))
                .andExpect(jsonPath("$.status").value("SUBMITTED"));
    }

    @Test
    @WithMockUser(roles = "APPLICANT")
    void createApplication_ShouldReturn400_WhenInvalidInput() throws Exception {
        // Given - missing required fields
        ApplicationDto applicationDto = new ApplicationDto();
        applicationDto.firstName = "John";

        // When & Then
        mockMvc.perform(post("/api/v1/applications")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(applicationDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "OFFICER")
    void getApplications_ShouldReturn200_WhenOfficer() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/applications")
                .param("page", "0")
                .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.pageable").exists());
    }

    @Test
    @WithMockUser(roles = "APPLICANT")
    void getApplications_ShouldReturn403_WhenApplicant() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/applications"))
                .andExpect(status().isForbidden());
    }

    @Test
    void getApplications_ShouldReturn401_WhenUnauthenticated() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/applications"))
                .andExpected(status().isUnauthorized());
    }
}
