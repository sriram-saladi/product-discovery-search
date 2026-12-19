
package com.example.demo;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {


public Optional<Product> updateProduct(Long id, Product updatedProduct) {

    return productRepository.findById(id)
            .map(existingProduct -> {
                updatedProduct.setId(id);
                updatedProduct.setCreatedAt(existingProduct.getCreatedAt());

                return productRepository.save(updatedProduct);
            });
}


    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Save a product
    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    // Get all products
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Get product by ID
    public Product getProductById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    // Delete product
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
}
