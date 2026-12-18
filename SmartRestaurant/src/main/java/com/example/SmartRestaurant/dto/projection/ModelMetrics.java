package com.example.SmartRestaurant.dto.projection;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ModelMetrics {
    private double mae;
    private double rmse;
    private double r2;
}
