package com.example.SmartRestaurant.dto.projection;

import lombok.*;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class IngredientPredictionDTO {
    private int isWeekend;
    private BigDecimal consumptionLag1;
    private BigDecimal consumptionLag7;
    private BigDecimal consumptionLag30;
    private int relatedProductQuantityLag1;
}
