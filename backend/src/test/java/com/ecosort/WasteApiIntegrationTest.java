package com.ecosort;

import com.ecosort.repository.WasteRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class WasteApiIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WasteRecordRepository repository;

    @BeforeEach
    void clearRecords() {
        repository.deleteAll();
    }

    @Test
    void classifiesPersistsAndCountsItemsAcrossApiEndpoints() throws Exception {
        mockMvc.perform(post("/api/waste/classify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"itemName\":\"banana peel\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category").value("BIODEGRADABLE"))
                .andExpect(jsonPath("$.classificationSource").value("RULE_BASED"))
                .andExpect(jsonPath("$.confidence").doesNotExist());

        mockMvc.perform(get("/api/waste/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.biodegradable").value(1));

        mockMvc.perform(get("/api/waste/history").param("q", "banana"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].itemName").value("banana peel"));
    }

    @Test
    void asksForMoreInformationInsteadOfGuessing() throws Exception {
        mockMvc.perform(post("/api/waste/classify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"itemName\":\"plastic bag\"}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("more detail")));
        org.junit.jupiter.api.Assertions.assertEquals(0, repository.count());
    }

    @Test
    void validatesInputAndRejectsUnsupportedAnalyticsPeriods() throws Exception {
        mockMvc.perform(post("/api/waste/classify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"itemName\":\"  \"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/waste/analytics").param("period", "forever"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsCategoriesGuideAndAnalyticsFromStoredRecords() throws Exception {
        mockMvc.perform(post("/api/waste/classify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"itemName\":\"AA battery\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/waste/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[2].count").value(1));

        mockMvc.perform(get("/api/waste/guide"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.entries", hasSize(8)));

        mockMvc.perform(get("/api/waste/analytics").param("period", "7d"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totals.hazardous").value(1))
                .andExpect(jsonPath("$.trend", hasSize(7)));
    }

    @Test
    void deletesSavedClassifications() throws Exception {
        Long id = repository.save(new com.ecosort.model.WasteRecord(
                "banana peel", com.ecosort.model.WasteCategory.BIODEGRADABLE,
                "reason", "dispose", "prepare", "impact", "RULE_BASED", null
        )).getId();

        mockMvc.perform(delete("/api/waste/{id}", id)).andExpect(status().isOk());
        mockMvc.perform(get("/api/waste/history")).andExpect(jsonPath("$", hasSize(0)));
        mockMvc.perform(delete("/api/waste/{id}", id)).andExpect(status().isNotFound());
    }
}
