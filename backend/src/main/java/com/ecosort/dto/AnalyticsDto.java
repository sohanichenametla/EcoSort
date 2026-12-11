package com.ecosort.dto;

import java.util.List;

public record AnalyticsDto(
        String period,
        List<TrendPoint> trend,
        List<PopularItem> popularItems,
        StatsDto totals
) {
    public record TrendPoint(String label, long biodegradable, long recyclable, long hazardous) {
    }

    public record PopularItem(String itemName, long count) {
    }
}
