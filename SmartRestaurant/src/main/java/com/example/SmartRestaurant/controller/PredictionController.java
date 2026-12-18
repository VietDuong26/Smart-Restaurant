package com.example.SmartRestaurant.controller;

import com.example.SmartRestaurant.dto.request.IngredientPredictRequest;
import com.example.SmartRestaurant.dto.response.ApiResponse;
import com.example.SmartRestaurant.dto.response.IngredientPredictResponse;
import com.example.SmartRestaurant.service.prediction.PredictionService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

import static com.example.SmartRestaurant.common.Constant.URL;

@RestController
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequestMapping(URL + "/prediction")
public class PredictionController {
    PredictionService service;
    @PostMapping("/{shopId}")
    @Operation(summary = "Dự đoán lượng tiêu thụ cho ngày được chỉ định")
    @PreAuthorize("hasAuthority('PERM_TOTAL_CONSUMPTION_PREDICT')")
    public ResponseEntity<ApiResponse<List<IngredientPredictResponse>>> predict(
            @PathVariable Long shopId,
            @RequestBody IngredientPredictRequest request
    ) {

        return ResponseEntity.status(200).body(new ApiResponse<>(
                200
                , "Thành công"
                , service.predict(request, shopId)
                , LocalDateTime.now()
        ));
    }
}
