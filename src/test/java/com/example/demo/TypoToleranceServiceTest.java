
package com.example.demo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TypoToleranceServiceTest {

    private final TypoToleranceService service =
            new TypoToleranceService();

    @Test
    void shouldCalculateInsertionDistance() {
        assertEquals(1, service.calculateDistance("cat", "cart"));
    }

    @Test
    void shouldCalculateDeletionDistance() {
        assertEquals(1, service.calculateDistance("apple", "aple"));
    }

    @Test
    void shouldCalculateReplacementDistance() {
        assertEquals(1, service.calculateDistance("cat", "cut"));
    }

    @Test
    void shouldReturnZeroForSameWords() {
        assertEquals(0, service.calculateDistance("apple", "apple"));
    }

    @Test
    void shouldIgnoreLetterCase() {
        assertEquals(0, service.calculateDistance("Samsung", "samsung"));
    }

    @Test
    void shouldHandleCompletelyDifferentWords() {
        assertEquals(3, service.calculateDistance("cat", "dog"));
    }
}
