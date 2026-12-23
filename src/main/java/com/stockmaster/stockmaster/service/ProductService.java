
package com.stockmaster.stockmaster.service;

import com.stockmaster.stockmaster.entity.Product;
import com.stockmaster.stockmaster.repository.ProductRepository;
import com.stockmaster.stockmaster.dto.DashboardResponse;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    // Constructor injection
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Add a new product
    public Product addProduct(Product product) {
        return productRepository.save(product);
    }

    // Get all products
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Get product by ID
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    // Update product
    public Product updateProduct(Long id, Product updatedProduct) {

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        existingProduct.setName(updatedProduct.getName());
        existingProduct.setCategory(updatedProduct.getCategory());
        existingProduct.setQuantity(updatedProduct.getQuantity());
        existingProduct.setPrice(updatedProduct.getPrice());
        existingProduct.setLowStockThreshold(updatedProduct.getLowStockThreshold());

        return productRepository.save(existingProduct);
    }

    // Delete product
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    // Get low-stock products
    public List<Product> getLowStockProducts() {
        return productRepository.findAll()
                .stream()
                .filter(product -> product.getQuantity() != null
                        && product.getLowStockThreshold() != null
                        && product.getQuantity() <= product.getLowStockThreshold())
                .toList();
    }

    // Calculate dashboard statistics using Java
    public DashboardResponse getDashboardData() {

        List<Product> products = productRepository.findAll();

        // Calculate total products
        long totalProducts = products.size();

        // Calculate total stock quantity
        int totalStock = products.stream()
                .mapToInt(product -> product.getQuantity())
                .sum();

        // Calculate low-stock products
        long lowStock = products.stream()
                .filter(product ->
                        product.getQuantity() <= product.getLowStockThreshold())
                .count();

        // Calculate total inventory value
        BigDecimal inventoryValue = products.stream()
                .map(product ->
                        product.getPrice().multiply(
                                BigDecimal.valueOf(product.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new DashboardResponse(
                totalProducts,
                totalStock,
                lowStock,
                inventoryValue
        );
    }
}
