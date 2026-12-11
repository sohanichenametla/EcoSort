package com.ecosort.service;

import com.ecosort.model.WasteCategory;

import java.util.Optional;

/**
 * Integration seam for a real project AI agent. No implementation is registered
 * until the agent source and its runtime configuration are available.
 */
public interface WasteClassificationAgent {
    Optional<AgentClassification> classify(String itemName);

    record AgentClassification(
            WasteCategory category,
            String reason,
            String disposalInstructions,
            String preparationInstructions,
            String environmentalImpact,
            Double confidence
    ) {
    }
}
