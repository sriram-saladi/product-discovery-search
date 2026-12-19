
package com.example.demo;

public class SearchResult {

    private Product product;
    private double score;

    public SearchResult(Product product, double score) {
        this.product = product;
        this.score = score;
    }

    public Product getProduct() {
        return product;
    }

    public double getScore() {
        return score;
    }
}
