package com.ecosort.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "waste_records")
public class WasteRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String itemName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private WasteCategory category;

    @Column(nullable = false, length = 500)
    private String reason;

    @Column(nullable = false, length = 700)
    private String disposalInstructions;

    @Column(nullable = false, length = 500)
    private String preparationInstructions;

    @Column(nullable = false, length = 500)
    private String environmentalImpact;

    @Column(length = 40, nullable = false)
    private String classificationSource;

    private Double confidence;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected WasteRecord() {
    }

    public WasteRecord(String itemName, WasteCategory category, String reason,
                       String disposalInstructions, String preparationInstructions,
                       String environmentalImpact, String classificationSource, Double confidence) {
        this.itemName = itemName;
        this.category = category;
        this.reason = reason;
        this.disposalInstructions = disposalInstructions;
        this.preparationInstructions = preparationInstructions;
        this.environmentalImpact = environmentalImpact;
        this.classificationSource = classificationSource;
        this.confidence = confidence;
    }

    @PrePersist
    void setCreatedAt() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public Long getId() { return id; }
    public String getItemName() { return itemName; }
    public WasteCategory getCategory() { return category; }
    public String getReason() { return reason; }
    public String getDisposalInstructions() { return disposalInstructions; }
    public String getPreparationInstructions() { return preparationInstructions; }
    public String getEnvironmentalImpact() { return environmentalImpact; }
    public String getClassificationSource() { return classificationSource; }
    public Double getConfidence() { return confidence; }
    public Instant getCreatedAt() { return createdAt; }
}
