
package com.example.demo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BM25ServiceTest {

    @Mock
    private ProductRepository productRepository;

    private BM25Service bm25Service;

    @BeforeEach
    void setUp() {
       bm25Service = new BM25Service(
        productRepository,
        new TypoToleranceService()
);
    }

    @Test
    void shouldRankProductWithMoreMatchingTermsHigher() {

        // Create Sony product
        Product sony = new Product();
        sony.setId(1L);
        sony.setName("Sony Wireless Headphones");
        sony.setBrand("Sony");
        sony.setCategory("Electronics");
        sony.setDescription(
                "Premium Bluetooth noise cancelling headphones"
        );

        // Create Samsung product
        Product samsung = new Product();
        samsung.setId(2L);
        samsung.setName("Samsung Galaxy Buds");
        samsung.setBrand("Samsung");
        samsung.setCategory("Electronics");
        samsung.setDescription("Wireless Bluetooth earbuds");

        // Mock database responses
        when(productRepository.findById(1L))
                .thenReturn(Optional.of(sony));

        when(productRepository.findById(2L))
                .thenReturn(Optional.of(samsung));

        // Add products to BM25 index
        bm25Service.indexProduct(sony);
        bm25Service.indexProduct(samsung);

        // Search
        List<SearchResult> results =
                bm25Service.searchWithScores("Bluetooth headphones");

        // Verify results
        assertEquals(2, results.size());

        assertEquals(
                "Sony Wireless Headphones",
                results.get(0).getProduct().getName()
        );

        assertTrue(
                results.get(0).getScore() >
                results.get(1).getScore()
        );
    }

    @Test
    void shouldReturnEmptyResultsForBlankQuery() {

        List<SearchResult> results =
                bm25Service.searchWithScores(" ");

        assertTrue(results.isEmpty());
    }
}
