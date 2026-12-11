package com.ecosort.service;

import com.ecosort.model.WasteCategory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class RuleBasedWasteClassifierTest {
    private final RuleBasedWasteClassifier classifier = new RuleBasedWasteClassifier();

    @Test
    void classifiesCommonOrganicWaste() {
        assertEquals(WasteCategory.BIODEGRADABLE,
                classifier.classify("banana peel").orElseThrow().category());
    }

    @Test
    void classifiesCommonRecyclables() {
        assertEquals(WasteCategory.RECYCLABLE,
                classifier.classify("clean plastic bottle").orElseThrow().category());
    }

    @Test
    void classifiesHazardousWaste() {
        assertEquals(WasteCategory.HAZARDOUS,
                classifier.classify("lithium battery").orElseThrow().category());
    }

    @Test
    void requestsClarificationForAmbiguousOrUnknownItems() {
        assertFalse(classifier.classify("plastic bag").isPresent());
        assertFalse(classifier.classify("mystery item").isPresent());
    }

    @Test
    void matchesWholePhrasesRatherThanPartialWords() {
        assertFalse(classifier.classify("newspaperish").isPresent());
        assertEquals(WasteCategory.HAZARDOUS,
                classifier.classify("expired medicines").orElseThrow().category());
    }
}
