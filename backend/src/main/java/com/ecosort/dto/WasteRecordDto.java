package com.ecosort.dto;

import com.ecosort.model.WasteCategory;
import com.ecosort.model.WasteRecord;

import java.time.Instant;

public record WasteRecordDto(
        Long id,
        String itemName,
        WasteCategory category,
        String reason,
        String disposalInstructions,
        String preparationInstructions,
        String environmentalImpact,
        String classificationSource,
        Double confidence,
        Instant createdAt
) {
    public static WasteRecordDto from(WasteRecord record) {
        return new WasteRecordDto(
                record.getId(), record.getItemName(), record.getCategory(), record.getReason(),
                record.getDisposalInstructions(), record.getPreparationInstructions(),
                record.getEnvironmentalImpact(), record.getClassificationSource(),
                record.getConfidence(), record.getCreatedAt()
        );
    }
}
