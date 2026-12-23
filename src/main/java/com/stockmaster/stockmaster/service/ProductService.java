
package com.stockmaster.stockmaster.service;

import com.stockmaster.stockmaster.dto.CategorySummaryResponse;
import com.stockmaster.stockmaster.dto.DashboardResponse;
import com.stockmaster.stockmaster.entity.Product;
import com.stockmaster.stockmaster.repository.ProductRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.stream.Collectors;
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

    // Search products by name using Java
    public List<Product> searchProducts(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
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

        long totalProducts = products.size();

        int totalStock = products.stream()
                .mapToInt(Product::getQuantity)
                .sum();

        long lowStock = products.stream()
                .filter(product ->
                        product.getQuantity() <= product.getLowStockThreshold())
                .count();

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
    // Filter products by category using Java
    public List<Product> filterProductsByCategory(String category) {
      return productRepository.findByCategoryIgnoreCase(category);
    }
    // Search products by name and category together
    public List<Product> searchAndFilterProducts(String name, String category) {
      return productRepository
            .findByNameContainingIgnoreCaseAndCategoryIgnoreCase(name, category);
  }
    // Calculate category-wise stock summary using Java
    public List<CategorySummaryResponse> getCategorySummary() {

        Map<String, Integer> summary = productRepository.findAll()
                .stream()
                .collect(Collectors.groupingBy(
                        Product::getCategory,
                        Collectors.summingInt(Product::getQuantity)
                ));

        return summary.entrySet()
                .stream()
                .map(entry -> new CategorySummaryResponse(
                        entry.getKey(),
                        entry.getValue()
                ))
                .toList();
    }
}
