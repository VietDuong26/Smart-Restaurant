package com.example.SmartRestaurant.dto.projection;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class IngredientTrainingDatasetDTO {
    private LocalDate date;
    private int isWeekend;
    private BigDecimal consumptionLag1;
    private BigDecimal consumptionLag7;
    private BigDecimal consumptionLag30;
    private int relatedProductQuantityLag1;
    private BigDecimal actualConsumption;
}
