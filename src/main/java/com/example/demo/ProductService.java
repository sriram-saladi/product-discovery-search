
package com.example.demo;

import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;

import java.util.List;
import java.util.Optional;
import java.util.Comparator;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final SearchIndexService searchIndexService;
    private final TrieService trieService;
    private final BM25Service bm25Service;

    public ProductService(
            ProductRepository productRepository,
            SearchIndexService searchIndexService,
            TrieService trieService,
            BM25Service bm25Service) {

        this.productRepository = productRepository;
        this.searchIndexService = searchIndexService;
        this.trieService = trieService;
        this.bm25Service = bm25Service;
    }

    // Search, filter, sort and paginate products with Redis caching
    @Cacheable(
        value = "productSearch",
        key = "T(java.util.Objects).toString(#keyword) + '_' + " +
              "T(java.util.Objects).toString(#category) + '_' + " +
              "T(java.util.Objects).toString(#brand) + '_' + " +
              "T(java.util.Objects).toString(#minPrice) + '_' + " +
              "T(java.util.Objects).toString(#maxPrice) + '_' + " +
              "T(java.util.Objects).toString(#sortBy) + '_' + " +
              "T(java.util.Objects).toString(#sortDir) + '_' + " +
              "#page + '_' + #size"
    )
    public List<SearchResult> searchProducts(
            String keyword,
            String category,
            String brand,
            Double minPrice,
            Double maxPrice,
            String sortBy,
            String sortDir,
            int page,
            int size) {

        if (page < 0 || size <= 0) {
            throw new IllegalArgumentException(
                    "Page must be 0 or greater and size must be greater than 0"
            );
        }

        List<SearchResult> results =
                bm25Service.searchWithScores(keyword);

        List<SearchResult> filteredResults = results.stream()
                .filter(result -> {
                    Product product = result.getProduct();

                    boolean categoryMatches =
                            category == null || category.isBlank()
                            || product.getCategory()
                                    .equalsIgnoreCase(category);

                    boolean brandMatches =
                            brand == null || brand.isBlank()
                            || product.getBrand()
                                    .equalsIgnoreCase(brand);

                    boolean minPriceMatches =
                            minPrice == null
                            || product.getPrice() >= minPrice;

                    boolean maxPriceMatches =
                            maxPrice == null
                            || product.getPrice() <= maxPrice;

                    return categoryMatches
                            && brandMatches
                            && minPriceMatches
                            && maxPriceMatches;
                })
                .toList();

        if (sortBy != null && !sortBy.isBlank()) {

            Comparator<SearchResult> comparator =
                    switch (sortBy.toLowerCase()) {

                case "price" ->
                        Comparator.comparingDouble(
                                result -> result.getProduct().getPrice());

                case "rating" ->
                        Comparator.comparingDouble(
                                result -> result.getProduct().getRating());

                case "popularity" ->
                        Comparator.comparingInt(
                                result -> result.getProduct().getPopularity());

                default -> throw new IllegalArgumentException(
                        "Invalid sort field. Use price, rating or popularity."
                );
            };

            if ("desc".equalsIgnoreCase(sortDir)) {
                comparator = comparator.reversed();
            }

            filteredResults = filteredResults.stream()
                    .sorted(comparator)
                    .toList();
        }

        int start = page * size;

        return filteredResults.stream()
                .skip(start)
                .limit(size)
                .toList();
    }

    // Create product and clear cached search results
    @CacheEvict(value = "productSearch", allEntries = true)
    public Product saveProduct(Product product) {

        Product savedProduct = productRepository.save(product);

        searchIndexService.indexProduct(savedProduct);
        trieService.indexProduct(savedProduct);
        bm25Service.indexProduct(savedProduct);

        return savedProduct;
    }

    // Get all products
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Get product by ID
    public Product getProductById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    // Update product and refresh all indexes
    @CacheEvict(value = "productSearch", allEntries = true)
    public Optional<Product> updateProduct(
            Long id, Product updatedProduct) {

        return productRepository.findById(id)
                .map(existingProduct -> {

                    updatedProduct.setId(id);
                    updatedProduct.setCreatedAt(
                            existingProduct.getCreatedAt()
                    );

                    Product savedProduct =
                            productRepository.save(updatedProduct);

                    searchIndexService.indexProduct(savedProduct);
                    trieService.indexProduct(savedProduct);
                    bm25Service.indexProduct(savedProduct);

                    return savedProduct;
                });
    }

    // Delete product and remove it from all indexes
    @CacheEvict(value = "productSearch", allEntries = true)
    public void deleteProduct(Long id) {

        productRepository.deleteById(id);

        searchIndexService.removeProduct(id);
        trieService.removeProduct(id);
        bm25Service.removeProduct(id);
    }
}
