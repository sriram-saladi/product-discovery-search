
package com.example.demo;

import org.springframework.stereotype.Service;
import org.springframework.boot.CommandLineRunner;

import java.util.*;

@Service
public class TrieService implements CommandLineRunner {

    // Each node represents one character
    private static class TrieNode {

        Map<Character, TrieNode> children = new HashMap<>();

        Set<String> productNames = new HashSet<>();
    }

    private TrieNode root = new TrieNode();

    private final ProductRepository productRepository;

    // Track product IDs and their names
    private final Map<Long, String> productNamesById = new HashMap<>();

    public TrieService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Add or update a product in the Trie
    public synchronized void indexProduct(Product product) {

        productNamesById.put(product.getId(), product.getName());

        rebuildTrie();
    }

    // Remove a product from the Trie
    public synchronized void removeProduct(Long productId) {

        productNamesById.remove(productId);

        rebuildTrie();
    }

    // Insert an individual word into the Trie
    private void insertWord(String word, String productName) {

        TrieNode current = root;

        for (char ch : word.toCharArray()) {

            current = current.children.computeIfAbsent(
                    ch, key -> new TrieNode()
            );
        }

        current.productNames.add(productName);
    }

    // Rebuild Trie using all current products
    private void rebuildTrie() {

        root = new TrieNode();

        for (String productName : productNamesById.values()) {

            if (productName == null || productName.isBlank()) {
                continue;
            }

            // Split product name into individual words
            String[] words = productName.toLowerCase()
                    .trim()
                    .split("\\W+");

            for (String word : words) {

                if (word.isBlank()) {
                    continue;
                }

                insertWord(word, productName);
            }
        }
    }

    // Autocomplete using a word prefix
    public synchronized List<String> autocomplete(String prefix) {

        if (prefix == null || prefix.isBlank()) {
            return Collections.emptyList();
        }

        String word = prefix.toLowerCase().trim();

        TrieNode current = root;

        // Find the prefix node
        for (char ch : word.toCharArray()) {

            current = current.children.get(ch);

            if (current == null) {
                return Collections.emptyList();
            }
        }

        // Collect matching product names
        Set<String> suggestions = new HashSet<>();

        collectSuggestions(current, suggestions);

        List<String> result = new ArrayList<>(suggestions);

        Collections.sort(result);

        return result;
    }

    // Collect suggestions from child nodes
    private void collectSuggestions(
            TrieNode node,
            Set<String> suggestions) {

        suggestions.addAll(node.productNames);

        for (TrieNode child : node.children.values()) {

            collectSuggestions(child, suggestions);
        }
    }

    // Load existing products when application starts
    @Override
    public void run(String... args) {

        System.out.println("Building Product Autocomplete Trie...");

        List<Product> products = productRepository.findAll();

        for (Product product : products) {

            productNamesById.put(
                    product.getId(),
                    product.getName()
            );
        }

        rebuildTrie();

        System.out.println(
                "Trie built with " + products.size() + " products!"
        );
    }
}
