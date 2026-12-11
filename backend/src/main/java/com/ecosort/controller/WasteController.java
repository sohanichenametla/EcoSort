package com.ecosort.controller;

import com.ecosort.dto.AnalyticsDto;
import com.ecosort.dto.CategoryDto;
import com.ecosort.dto.ClassifyRequest;
import com.ecosort.dto.GuideDto;
import com.ecosort.dto.StatsDto;
import com.ecosort.dto.WasteRecordDto;
import com.ecosort.model.WasteCategory;
import com.ecosort.service.WasteService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/waste")
public class WasteController {
    private final WasteService service;

    public WasteController(WasteService service) {
        this.service = service;
    }

    @PostMapping("/classify")
    public WasteRecordDto classify(@Valid @RequestBody ClassifyRequest request) {
        return service.classify(request.itemName());
    }

    @GetMapping("/history")
    public List<WasteRecordDto> history(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) WasteCategory category
    ) {
        return service.history(q, category);
    }

    @GetMapping("/stats")
    public StatsDto stats() {
        return service.stats();
    }

    @GetMapping("/categories")
    public List<CategoryDto> categories() {
        return service.categories();
    }

    @GetMapping("/analytics")
    public AnalyticsDto analytics(@RequestParam(defaultValue = "7d") String period) {
        return service.analytics(period);
    }

    @GetMapping("/guide")
    public GuideDto guide() {
        return service.guide();
    }

    @GetMapping("/tip")
    public Map<String, String> tip() {
        return Map.of("tip", service.dailyTip());
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable long id) {
        service.delete(id);
    }
}
