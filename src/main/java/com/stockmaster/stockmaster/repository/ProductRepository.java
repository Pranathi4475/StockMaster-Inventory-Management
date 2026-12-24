
package com.stockmaster.stockmaster.repository;

import com.stockmaster.stockmaster.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Existing methods
    List<Product> findByNameContainingIgnoreCase(String name);

    List<Product> findByCategoryIgnoreCase(String category);

    List<Product> findByNameContainingIgnoreCaseAndCategoryIgnoreCase(
            String name, String category);

    // Get all products belonging to a particular user
    List<Product> findByOwnerId(Long userId);

    // Search products belonging to a particular user
    List<Product> findByOwnerIdAndNameContainingIgnoreCase(
            Long userId, String name);

    // Filter products by category for a particular user
    List<Product> findByOwnerIdAndCategoryIgnoreCase(
            Long userId, String category);

    // Search and filter together for a particular user
    List<Product> findByOwnerIdAndNameContainingIgnoreCaseAndCategoryIgnoreCase(
            Long userId, String name, String category);
}
