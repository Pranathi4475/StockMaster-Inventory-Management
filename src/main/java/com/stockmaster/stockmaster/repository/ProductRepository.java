
package com.stockmaster.stockmaster.repository;

import com.stockmaster.stockmaster.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Search products by name
    List<Product> findByNameContainingIgnoreCase(String name);

    // Filter products by category
    List<Product> findByCategoryIgnoreCase(String category);

    // Search by name and filter by category together
    List<Product> findByNameContainingIgnoreCaseAndCategoryIgnoreCase(
            String name, String category);
}
