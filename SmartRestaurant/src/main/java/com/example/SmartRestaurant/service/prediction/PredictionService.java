package com.example.SmartRestaurant.service.prediction;

import com.example.SmartRestaurant.dto.request.IngredientPredictRequest;

import java.math.BigDecimal;
import java.util.List;

public interface PredictionService {
    List<BigDecimal> predict(IngredientPredictRequest request,Long shopId);
}
