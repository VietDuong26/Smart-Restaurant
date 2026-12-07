package com.example.SmartRestaurant.dto.response;

import lombok.*;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class DailyIngredientConsumptionResponse {
    private Long ingredientId;
    private String ingredientName;
    private BigDecimal totalConsumption;
}
