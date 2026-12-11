package com.ecosort.dto;

import com.ecosort.model.WasteCategory;

import java.util.List;

public record CategoryDto(
        WasteCategory id,
        String name,
        String description,
        String color,
        List<String> examples,
        String disposal,
        String environmentalBenefit,
        long count
) {
}
