
package com.ecosort.service;

import com.ecosort.model.WasteCategory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class RuleBasedWasteClassifierTest {

    private final RuleBasedWasteClassifier classifier =
            new RuleBasedWasteClassifier();

    @Test
    void classifiesCommonOrganicWaste() {
        assertEquals(WasteCategory.BIODEGRADABLE,
                classifier.classify("banana peel").orElseThrow().category());

        assertEquals(WasteCategory.BIODEGRADABLE,
                classifier.classify("orange peels").orElseThrow().category());

        assertEquals(WasteCategory.BIODEGRADABLE,
                classifier.classify("vegetable waste").orElseThrow().category());

        assertEquals(WasteCategory.BIODEGRADABLE,
                classifier.classify("coffee grounds").orElseThrow().category());

        assertEquals(WasteCategory.BIODEGRADABLE,
                classifier.classify("grass clippings").orElseThrow().category());
    }

    @Test
    void classifiesCommonRecyclables() {
        assertEquals(WasteCategory.RECYCLABLE,
                classifier.classify("clean plastic bottle").orElseThrow().category());

        assertEquals(WasteCategory.RECYCLABLE,
                classifier.classify("PET bottle").orElseThrow().category());

        assertEquals(WasteCategory.RECYCLABLE,
                classifier.classify("cardboard box").orElseThrow().category());

        assertEquals(WasteCategory.RECYCLABLE,
                classifier.classify("newspaper").orElseThrow().category());

        assertEquals(WasteCategory.RECYCLABLE,
                classifier.classify("glass jar").orElseThrow().category());

        assertEquals(WasteCategory.RECYCLABLE,
                classifier.classify("aluminium can").orElseThrow().category());
    }

    @Test
    void classifiesHazardousWaste() {
        assertEquals(WasteCategory.HAZARDOUS,
                classifier.classify("lithium battery").orElseThrow().category());

        assertEquals(WasteCategory.HAZARDOUS,
                classifier.classify("old laptop").orElseThrow().category());

        assertEquals(WasteCategory.HAZARDOUS,
                classifier.classify("power bank").orElseThrow().category());

        assertEquals(WasteCategory.HAZARDOUS,
                classifier.classify("expired medicines").orElseThrow().category());

        assertEquals(WasteCategory.HAZARDOUS,
                classifier.classify("pesticide").orElseThrow().category());
        assertEquals(WasteCategory.HAZARDOUS,
                classifier.classify("fluorescent light bulb").orElseThrow().category());        
    }

    @Test
    void requestsClarificationForAmbiguousItems() {
        assertFalse(classifier.classify("plastic bag").isPresent());
        assertFalse(classifier.classify("plastic phone case").isPresent());
        assertFalse(classifier.classify("silicone phone case").isPresent());
        assertFalse(classifier.classify("styrofoam").isPresent());
        assertFalse(classifier.classify("mixed material packaging").isPresent());
        assertFalse(classifier.classify("broken glass").isPresent());
        assertFalse(classifier.classify("LED light bulb").isPresent());
    }

    @Test
    void requestsClarificationForUnknownItems() {
        assertFalse(classifier.classify("mystery item").isPresent());
        assertFalse(classifier.classify("unknown object").isPresent());
    }

    @Test
    void handlesEmptyAndNullInput() {
        assertFalse(classifier.classify("").isPresent());
        assertFalse(classifier.classify("   ").isPresent());
        assertFalse(classifier.classify(null).isPresent());
    }

    @Test
    void matchesWholePhrasesRatherThanPartialWords() {
        assertFalse(classifier.classify("newspaperish").isPresent());

        assertEquals(WasteCategory.HAZARDOUS,
                classifier.classify("expired medicines").orElseThrow().category());
    }
}
