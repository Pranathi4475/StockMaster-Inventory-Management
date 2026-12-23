
package com.stockmaster.stockmaster.dto;

public class CategorySummaryResponse {

    private String category;
    private int totalStock;

    public CategorySummaryResponse(String category, int totalStock) {
        this.category = category;
        this.totalStock = totalStock;
    }

    public String getCategory() {
        return category;
    }

    public int getTotalStock() {
        return totalStock;
    }
}
