
package com.stockmaster.stockmaster.dto;

import java.math.BigDecimal;

public class DashboardResponse {

    private long totalProducts;
    private int totalStock;
    private long lowStock;
    private BigDecimal inventoryValue;

    public DashboardResponse(
            long totalProducts,
            int totalStock,
            long lowStock,
            BigDecimal inventoryValue) {

        this.totalProducts = totalProducts;
        this.totalStock = totalStock;
        this.lowStock = lowStock;
        this.inventoryValue = inventoryValue;
    }

    public long getTotalProducts() {
        return totalProducts;
    }

    public int getTotalStock() {
        return totalStock;
    }

    public long getLowStock() {
        return lowStock;
    }

    public BigDecimal getInventoryValue() {
        return inventoryValue;
    }
}
