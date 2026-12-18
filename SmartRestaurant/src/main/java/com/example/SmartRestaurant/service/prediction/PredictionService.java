package com.example.SmartRestaurant.service.prediction;

import com.example.SmartRestaurant.dto.request.IngredientPredictRequest;
import com.example.SmartRestaurant.dto.response.IngredientPredictResponse;

import java.util.List;

public interface PredictionService {
    List<IngredientPredictResponse> predict(IngredientPredictRequest request, Long shopId);
}
