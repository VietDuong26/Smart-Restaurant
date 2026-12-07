package com.example.SmartRestaurant.dto.response;

import lombok.*;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class LowStockIngredientResponse {
    private Long ingredientId;
    private String ingredientName;
    private BigDecimal minStock;
    private BigDecimal currentStock;
}
