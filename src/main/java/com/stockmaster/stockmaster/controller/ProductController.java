
package com.stockmaster.stockmaster.controller;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.stockmaster.stockmaster.entity.Product;
import com.stockmaster.stockmaster.entity.User;
import com.stockmaster.stockmaster.service.ProductService;
import com.stockmaster.stockmaster.repository.UserRepository;
import com.stockmaster.stockmaster.dto.CategorySummaryResponse;
import com.stockmaster.stockmaster.dto.DashboardResponse;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    private final UserRepository userRepository;

    public ProductController(
            ProductService productService,
            UserRepository userRepository) {

        this.productService = productService;
        this.userRepository = userRepository;
    }

    // Get the ID of the currently logged-in user
    private Long getCurrentUserId(Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return user.getId();
    }

    // Add a new product
    @PostMapping
    public Product addProduct(
            @Valid @RequestBody Product product,
            Authentication authentication) {

        Long userId = getCurrentUserId(authentication);

        return productService.addProduct(product, userId);
    }

    // Get all products belonging to the logged-in user
    @GetMapping
    public List<Product> getAllProducts(Authentication authentication) {

        Long userId = getCurrentUserId(authentication);

        return productService.getAllProducts(userId);
    }

    // Search products by name and optionally by category
    @GetMapping("/search")
    public List<Product> searchProducts(
            @RequestParam String name,
            @RequestParam(required = false) String category,
            Authentication authentication) {

        Long userId = getCurrentUserId(authentication);

        if (category != null && !category.isBlank()) {
            return productService.searchAndFilterProducts(
                    name, category, userId);
        }

        return productService.searchProducts(name, userId);
    }

    // Get product by ID
    @GetMapping("/{id}")
    public Product getProductById(
            @PathVariable Long id,
            Authentication authentication) {

        Long userId = getCurrentUserId(authentication);

        return productService.getProductById(id, userId)
                .orElseThrow(() ->
                        new RuntimeException("Product not found"));
    }

    // Get category-wise stock summary
    @GetMapping("/category-summary")
    public List<CategorySummaryResponse> getCategorySummary(
            Authentication authentication) {

        Long userId = getCurrentUserId(authentication);

        return productService.getCategorySummary(userId);
    }

    // Update product
    @PutMapping("/{id}")
    public Product updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody Product product,
            Authentication authentication) {

        Long userId = getCurrentUserId(authentication);

        return productService.updateProduct(id, product, userId);
    }

    // Delete product
    @DeleteMapping("/{id}")
    public String deleteProduct(
            @PathVariable Long id,
            Authentication authentication) {

        Long userId = getCurrentUserId(authentication);

        productService.deleteProduct(id, userId);

        return "Product deleted successfully";
    }

    // Get low-stock products
    @GetMapping("/low-stock")
    public List<Product> getLowStockProducts(
            Authentication authentication) {

        Long userId = getCurrentUserId(authentication);

        return productService.getLowStockProducts(userId);
    }

    // Filter products by category
    @GetMapping("/filter")
    public List<Product> filterProductsByCategory(
            @RequestParam String category,
            Authentication authentication) {

        Long userId = getCurrentUserId(authentication);

        return productService.filterProductsByCategory(
                category, userId);
    }

    // Get dashboard statistics
    @GetMapping("/dashboard")
    public DashboardResponse getDashboardData(
            Authentication authentication) {

        Long userId = getCurrentUserId(authentication);

        return productService.getDashboardData(userId);
    }
}
