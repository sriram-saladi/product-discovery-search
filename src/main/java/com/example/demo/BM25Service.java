
package com.example.demo;

import org.springframework.stereotype.Service;
import org.springframework.boot.CommandLineRunner;

import java.util.*;

@Service
public class BM25Service implements CommandLineRunner {

    private final ProductRepository productRepository;
    private final TypoToleranceService typoToleranceService;

    // Product ID -> word -> frequency
    private final Map<Long, Map<String, Integer>> termFrequencies =
            new HashMap<>();

    // Product ID -> total number of words
    private final Map<Long, Integer> documentLengths =
            new HashMap<>();

    // BM25 tuning parameters
    private static final double K1 = 1.5;
    private static final double B = 0.75;

    public BM25Service(
        ProductRepository productRepository,
        TypoToleranceService typoToleranceService) {

    this.productRepository = productRepository;
    this.typoToleranceService = typoToleranceService;
}

    // Add or update a product in the BM25 index
    public synchronized void indexProduct(Product product) {

        removeProduct(product.getId());

        String text = product.getName() + " "
                + product.getBrand() + " "
                + product.getCategory() + " "
                + product.getDescription();

        String[] words = text.toLowerCase().split("\\W+");

        Map<String, Integer> frequencies = new HashMap<>();

        int length = 0;

        for (String word : words) {

            if (word.isBlank()) {
                continue;
            }

            frequencies.merge(word, 1, Integer::sum);
            length++;
        }

        termFrequencies.put(product.getId(), frequencies);
        documentLengths.put(product.getId(), length);
    }

    // Remove a product from the BM25 index
    public synchronized void removeProduct(Long productId) {

        if (productId == null) {
            return;
        }

        termFrequencies.remove(productId);
        documentLengths.remove(productId);
    }

    // Calculate BM25 relevance score
    private double calculateScore(
            Map<String, Integer> frequencies,
            int documentLength,
            double averageLength,
            Map<String, Integer> documentFrequency,
            Set<String> queryTerms,
            int totalDocuments) {

        double score = 0.0;

        for (String term : queryTerms) {

            int tf = frequencies.getOrDefault(term, 0);

            if (tf == 0) {
                continue;
            }

            int df = documentFrequency.getOrDefault(term, 0);

            double idf = Math.log(
                    1.0 + (totalDocuments - df + 0.5) / (df + 0.5)
            );

            double numerator = tf * (K1 + 1);

            double denominator = tf + K1 * (
                    1 - B + B * documentLength / averageLength
            );

            score += idf * numerator / denominator;
        }

        return score;
    }

   
public synchronized List<SearchResult> searchWithScores(String query) {

    if (query == null || query.isBlank()
            || termFrequencies.isEmpty()) {
        return Collections.emptyList();
    }

    
Set<String> queryTerms = new HashSet<>(
        Arrays.asList(query.toLowerCase().trim().split("\\W+"))
);

queryTerms.remove("");

// Build vocabulary from indexed products
Set<String> vocabulary = new HashSet<>();

for (Map<String, Integer> frequencies : termFrequencies.values()) {
    vocabulary.addAll(frequencies.keySet());
}

// Correct spelling mistakes
Set<String> correctedQueryTerms = new HashSet<>();

for (String term : queryTerms) {

    String correctedWord =
            typoToleranceService.findClosestWord(term, vocabulary);

    correctedQueryTerms.add(correctedWord);
}

queryTerms = correctedQueryTerms;


    int totalDocuments = termFrequencies.size();

    double averageLength = documentLengths.values()
            .stream()
            .mapToInt(Integer::intValue)
            .average()
            .orElse(1.0);

    Map<String, Integer> documentFrequency = new HashMap<>();

    for (String term : queryTerms) {

        int count = 0;

        for (Map<String, Integer> frequencies :
                termFrequencies.values()) {

            if (frequencies.containsKey(term)) {
                count++;
            }
        }

        documentFrequency.put(term, count);
    }

    Map<Long, Double> scores = new HashMap<>();

    for (Long productId : termFrequencies.keySet()) {

        double score = calculateScore(
                termFrequencies.get(productId),
                documentLengths.get(productId),
                averageLength,
                documentFrequency,
                queryTerms,
                totalDocuments
        );

        if (score > 0) {
            scores.put(productId, score);
        }
    }

    List<SearchResult> results = new ArrayList<>();

    for (Map.Entry<Long, Double> entry : scores.entrySet()) {

        Product product = productRepository
                .findById(entry.getKey())
                .orElse(null);

        if (product != null) {
            results.add(new SearchResult(
                    product,
                    entry.getValue()
            ));
        }
    }

    results.sort(
            Comparator.comparingDouble(SearchResult::getScore)
                    .reversed()
    );

    return results;
}

public synchronized List<Long> search(String query) {

    return searchWithScores(query)
            .stream()
            .map(result -> result.getProduct().getId())
            .toList();
}

    // Build BM25 index when application starts
    @Override
    public void run(String... args) {

        System.out.println("Building BM25 Search Index...");

        List<Product> products = productRepository.findAll();

        for (Product product : products) {
            indexProduct(product);
        }

        System.out.println(
                "BM25 index built with " + products.size() + " products!"
        );
    }
}
