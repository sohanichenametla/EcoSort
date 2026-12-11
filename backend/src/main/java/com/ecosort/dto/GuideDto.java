package com.ecosort.dto;

import java.util.List;

public record GuideDto(List<GuideEntry> entries) {
    public record GuideEntry(String title, String category, String description, List<String> steps, boolean safetyWarning) {
    }
}
