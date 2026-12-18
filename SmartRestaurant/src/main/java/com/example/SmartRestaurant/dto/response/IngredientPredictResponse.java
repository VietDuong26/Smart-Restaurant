package com.example.SmartRestaurant.dto.response;

import com.example.SmartRestaurant.dto.projection.ModelMetrics;
import lombok.*;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class IngredientPredictResponse {
    private IngredientResponse ingredient;
    private BigDecimal predictConsumption;
    private ModelMetrics metrics;
}
