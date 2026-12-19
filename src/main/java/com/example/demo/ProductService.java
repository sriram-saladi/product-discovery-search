
package com.example.demo;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final SearchIndexService searchIndexService;

    public ProductService(
            ProductRepository productRepository,
            SearchIndexService searchIndexService) {

        this.productRepository = productRepository;
        this.searchIndexService = searchIndexService;
    }

    // Search products using custom inverted index
    public List<Product> searchProducts(String keyword) {

        Set<Long> productIds = searchIndexService.search(keyword);

        return productRepository.findAllById(productIds);
    }

    // Create product and update search index
    public Product saveProduct(Product product) {

        Product savedProduct = productRepository.save(product);

        searchIndexService.indexProduct(savedProduct);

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

    // Update product and refresh search index
    public Optional<Product> updateProduct(Long id, Product updatedProduct) {

        return productRepository.findById(id)
                .map(existingProduct -> {

                    updatedProduct.setId(id);
                    updatedProduct.setCreatedAt(existingProduct.getCreatedAt());

                    Product savedProduct = productRepository.save(updatedProduct);

                    searchIndexService.indexProduct(savedProduct);

                    return savedProduct;
                });
    }

    // Delete product and remove it from search index
    public void deleteProduct(Long id) {

        productRepository.deleteById(id);

        searchIndexService.removeProduct(id);
    }
}
