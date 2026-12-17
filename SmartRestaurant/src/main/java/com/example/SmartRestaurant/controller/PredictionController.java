package com.example.SmartRestaurant.controller;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.example.SmartRestaurant.common.Constant.URL;

@RestController
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequestMapping(URL + "/prediction")
public class PredictionController {
//    PredictionService service;
//    @PostMapping("/{shopId}")
//    @Operation(summary = "Dự đoán lượng tiêu thụ cho ngày được chỉ định")
//    @PreAuthorize("hasAuthority('PERM_TOTAL_CONSUMPTION_PREDICT')")
//    public ResponseEntity<ApiResponse<?>> predict(
//            @PathVariable Long shopId,
//            @RequestBody IngredientPredictRequest request
//    ) {
//
//        return ResponseEntity.status(201).body(new ApiResponse<>(
//                201
//                , "Thành công"
//                , service.predict(request, shopId)
//                , LocalDateTime.now()
//        ));
//    }
}
