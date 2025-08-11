package com.example.mortgage.service;

import com.example.mortgage.domain.ApplicationEntity;
import com.example.mortgage.domain.DecisionEntity;
import com.example.mortgage.domain.UserEntity;
import com.example.mortgage.dto.DecisionDto;
import com.example.mortgage.dto.DecisionRequestDto;
import com.example.mortgage.exception.UnauthorizedAccessException;
import com.example.mortgage.mapper.DecisionMapper;
import com.example.mortgage.repository.DecisionRepository;
import com.example.mortgage.repository.UserRepository;
import com.example.mortgage.security.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing application decisions.
 */
@Service
@Transactional
public class DecisionService {
    
    private static final Logger logger = LoggerFactory.getLogger(DecisionService.class);
    
    private final DecisionRepository decisionRepository;
    private final UserRepository userRepository;
    private final DecisionMapper decisionMapper;

    public DecisionService(DecisionRepository decisionRepository,
                          UserRepository userRepository,
                          DecisionMapper decisionMapper) {
        this.decisionRepository = decisionRepository;
        this.userRepository = userRepository;
        this.decisionMapper = decisionMapper;
    }

    /**
     * Create a decision for an application.
     */
    public DecisionDto createDecision(ApplicationEntity application, DecisionRequestDto decisionRequest) {
        logger.info("Creating decision for application: {} - decision: {}", 
                   application.getId(), decisionRequest.decision);
        
        // Get current officer
        UUID currentUserId = SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new UnauthorizedAccessException("User not authenticated"));
        
        UserEntity officer = userRepository.findById(currentUserId)
                .orElseThrow(() -> new UnauthorizedAccessException("Officer not found"));
        
        // Create decision entity
        DecisionEntity decision = new DecisionEntity(application, officer, 
                                                   decisionRequest.decision, decisionRequest.comments);
        
        // Save decision
        DecisionEntity savedDecision = decisionRepository.save(decision);
        
        logger.info("Decision created with ID: {}", savedDecision.getId());
        return decisionMapper.toDto(savedDecision);
    }

    /**
     * Get decisions for an application.
     */
    @Transactional(readOnly = true)
    public List<DecisionDto> getDecisionsByApplicationId(UUID applicationId) {
        logger.debug("Retrieving decisions for application: {}", applicationId);
        
        List<DecisionEntity> decisions = decisionRepository.findByApplicationId(applicationId);
        return decisions.stream()
                .map(decisionMapper::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Get the latest decision for an application.
     */
    @Transactional(readOnly = true)
    public DecisionDto getLatestDecisionByApplicationId(UUID applicationId) {
        logger.debug("Retrieving latest decision for application: {}", applicationId);
        
        return decisionRepository.findTopByApplicationIdOrderByDecisionDateDesc(applicationId)
                .map(decisionMapper::toDto)
                .orElse(null);
    }
}
