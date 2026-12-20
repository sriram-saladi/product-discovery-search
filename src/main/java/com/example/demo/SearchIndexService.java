
package com.example.demo;

import org.springframework.stereotype.Service;
import org.springframework.boot.CommandLineRunner;

import java.util.*;

@Service
public class SearchIndexService implements CommandLineRunner {

    private final Map<String, Set<Long>> invertedIndex = new HashMap<>();

    private final ProductRepository productRepository;

    private final TypoToleranceService typoToleranceService;

    public SearchIndexService(
            ProductRepository productRepository,
            TypoToleranceService typoToleranceService) {

        this.productRepository = productRepository;
        this.typoToleranceService = typoToleranceService;
    }

    // Add product to the inverted index
    public void indexProduct(Product product) {

        // Remove old entries first, if this product was already indexed
        removeProduct(product.getId());

        String text = product.getName() + " "
                + product.getBrand() + " "
                + product.getCategory() + " "
                + product.getDescription();

        String[] words = text.toLowerCase().split("\\W+");

        for (String word : words) {

            if (word.isBlank()) {
                continue;
            }

            invertedIndex
                    .computeIfAbsent(word, key -> new HashSet<>())
                    .add(product.getId());
        }
    }

    // Remove product from the inverted index
    public void removeProduct(Long productId) {

        if (productId == null) {
            return;
        }

        Iterator<Map.Entry<String, Set<Long>>> iterator =
                invertedIndex.entrySet().iterator();

        while (iterator.hasNext()) {

            Map.Entry<String, Set<Long>> entry = iterator.next();

            entry.getValue().remove(productId);

            // Remove words that no longer belong to any product
            if (entry.getValue().isEmpty()) {
                iterator.remove();
            }
        }
    }

    // Search products using typo-tolerant keyword matching
    public Set<Long> search(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return Collections.emptySet();
        }

        String[] words = keyword.toLowerCase().trim().split("\\W+");

        Set<Long> result = null;

        for (String word : words) {

            if (word.isBlank()) {
                continue;
            }

            // Correct the word if a vocabulary match is within 1 edit
            String correctedWord = typoToleranceService.findClosestWord(
                    word,
                    invertedIndex.keySet()
            );

            Set<Long> matchingProducts =
                    invertedIndex.getOrDefault(
                            correctedWord,
                            Collections.emptySet()
                    );

            if (result == null) {
                result = new HashSet<>(matchingProducts);
            } else {
                result.retainAll(matchingProducts);
            }
        }

        return result == null ? Collections.emptySet() : result;
    }

    // Build index when application starts
    @Override
    public void run(String... args) {

        System.out.println("Building Product Search Index...");

        List<Product> products = productRepository.findAll();

        System.out.println("Products fetched: " + products.size());

        for (Product product : products) {
            indexProduct(product);
            System.out.println("Indexed: " + product.getName());
        }

        System.out.println("Indexed " + products.size() + " products!");
    }
}
