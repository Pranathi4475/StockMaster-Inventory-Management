
package com.stockmaster.stockmaster.service;

import com.stockmaster.stockmaster.dto.CategorySummaryResponse;
import com.stockmaster.stockmaster.dto.DashboardResponse;
import com.stockmaster.stockmaster.entity.Product;
import com.stockmaster.stockmaster.entity.User;
import com.stockmaster.stockmaster.repository.ProductRepository;
import com.stockmaster.stockmaster.repository.UserRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.math.BigDecimal;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public ProductService(
            ProductRepository productRepository,
            UserRepository userRepository) {

        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    // Find the logged-in user
    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // Find a product only if it belongs to the logged-in user
    private Product getUserProduct(Long id, Long userId) {
        return productRepository.findByOwnerId(userId)
                .stream()
                .filter(product -> product.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    // Add a new product
    public Product addProduct(Product product, Long userId) {
        product.setOwner(getUser(userId));
        return productRepository.save(product);
    }

    // Get all products belonging to the user
    public List<Product> getAllProducts(Long userId) {
        return productRepository.findByOwnerId(userId);
    }

    // Search products by name
    public List<Product> searchProducts(String name, Long userId) {
        return productRepository
                .findByOwnerIdAndNameContainingIgnoreCase(userId, name);
    }

    // Get product by ID
    public Optional<Product> getProductById(Long id, Long userId) {
        return productRepository.findByOwnerId(userId)
                .stream()
                .filter(product -> product.getId().equals(id))
                .findFirst();
    }

    // Update product
    public Product updateProduct(
            Long id, Product updatedProduct, Long userId) {

        Product existingProduct = getUserProduct(id, userId);

        existingProduct.setName(updatedProduct.getName());
        existingProduct.setCategory(updatedProduct.getCategory());
        existingProduct.setQuantity(updatedProduct.getQuantity());
        existingProduct.setPrice(updatedProduct.getPrice());
        existingProduct.setLowStockThreshold(
                updatedProduct.getLowStockThreshold());

        return productRepository.save(existingProduct);
    }

    // Delete product
    public void deleteProduct(Long id, Long userId) {
        Product product = getUserProduct(id, userId);
        productRepository.delete(product);
    }

    // Get low-stock products
    public List<Product> getLowStockProducts(Long userId) {
        return getAllProducts(userId)
                .stream()
                .filter(product ->
                        product.getQuantity() != null
                        && product.getLowStockThreshold() != null
                        && product.getQuantity()
                                <= product.getLowStockThreshold())
                .toList();
    }

    // Calculate dashboard statistics
    public DashboardResponse getDashboardData(Long userId) {

        List<Product> products = getAllProducts(userId);

        long totalProducts = products.size();

        int totalStock = products.stream()
                .mapToInt(product -> product.getQuantity())
                .sum();

        long lowStock = products.stream()
                .filter(product ->
                        product.getQuantity()
                        <= product.getLowStockThreshold())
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

    // Filter products by category
    public List<Product> filterProductsByCategory(
            String category, Long userId) {

        return productRepository
                .findByOwnerIdAndCategoryIgnoreCase(userId, category);
    }

    // Search and filter products together
    public List<Product> searchAndFilterProducts(
            String name, String category, Long userId) {

        return productRepository
                .findByOwnerIdAndNameContainingIgnoreCaseAndCategoryIgnoreCase(
                        userId, name, category);
    }

    // Calculate category-wise stock summary
    public List<CategorySummaryResponse> getCategorySummary(Long userId) {

        Map<String, Integer> summary = getAllProducts(userId)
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
