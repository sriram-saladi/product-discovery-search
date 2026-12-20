
package com.example.demo;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class DummyJsonImportService {

    private final RestClient restClient;
    private final ProductService productService;

    public DummyJsonImportService(ProductService productService) {

    this.restClient = RestClient.create();
    this.productService = productService;
}

    public int importProducts() {

        DummyJsonResponse response = restClient.get()
                .uri("https://dummyjson.com/products?limit=194")
                .retrieve()
                .body(DummyJsonResponse.class);

        if (response == null || response.getProducts() == null) {
            throw new IllegalStateException(
                    "Could not retrieve products from DummyJSON"
            );
        }

        int importedCount = 0;

        for (DummyJsonProduct item : response.getProducts()) {

            Product product = new Product();

            product.setName(item.getTitle());
            product.setDescription(item.getDescription());
            product.setBrand(
                    item.getBrand() == null ? "Unknown" : item.getBrand()
            );
            product.setCategory(item.getCategory());
            product.setPrice(item.getPrice());
            product.setRating(item.getRating());
            product.setStock(item.getStock());
            product.setImageUrl(item.getThumbnail());
            product.setPopularity(0);

            productService.saveProduct(product);

            importedCount++;
        }

        return importedCount;
    }
}
