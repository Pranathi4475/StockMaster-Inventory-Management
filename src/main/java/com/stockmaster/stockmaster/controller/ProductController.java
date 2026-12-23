
package com.stockmaster.stockmaster.controller;

import com.stockmaster.stockmaster.entity.Product;
import com.stockmaster.stockmaster.service.ProductService;
import com.stockmaster.stockmaster.dto.CategorySummaryResponse;
import com.stockmaster.stockmaster.dto.DashboardResponse;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Add a new product
    @PostMapping
    public Product addProduct(@Valid @RequestBody Product product) {
        return productService.addProduct(product);
    }

    // Get all products
    @GetMapping
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    // Search products by name and optionally by category
    @GetMapping("/search")
    public List<Product> searchProducts(
            @RequestParam String name,
            @RequestParam(required = false) String category) {

        if (category != null && !category.isBlank()) {
            return productService.searchAndFilterProducts(name, category);
        }

        return productService.searchProducts(name);
    }

    // Get product by ID
    @GetMapping("/{id}")
    public Product getProductById(@PathVariable Long id) {
        return productService.getProductById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    // Get category-wise stock summary
    @GetMapping("/category-summary")
    public List<CategorySummaryResponse> getCategorySummary() {
        return productService.getCategorySummary();
    }

    // Update product
    @PutMapping("/{id}")
    public Product updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody Product product) {
        return productService.updateProduct(id, product);
    }

    // Delete product
    @DeleteMapping("/{id}")
    public String deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return "Product deleted successfully";
    }

    // Get low-stock products
    @GetMapping("/low-stock")
    public List<Product> getLowStockProducts() {
        return productService.getLowStockProducts();
    }

    // Filter products by category
    @GetMapping("/filter")
    public List<Product> filterProductsByCategory(
            @RequestParam String category) {
        return productService.filterProductsByCategory(category);
    }

    // Get dashboard statistics
    @GetMapping("/dashboard")
    public DashboardResponse getDashboardData() {
        return productService.getDashboardData();
    }
}
