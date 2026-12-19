
package com.example.demo;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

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

    // Search and rank products using BM25
    public List<SearchResult> searchProducts(String keyword) {

        return bm25Service.searchWithScores(keyword);
    }

    // Create product and update all indexes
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
    public void deleteProduct(Long id) {

        productRepository.deleteById(id);

        searchIndexService.removeProduct(id);
        trieService.removeProduct(id);
        bm25Service.removeProduct(id);
    }
}
