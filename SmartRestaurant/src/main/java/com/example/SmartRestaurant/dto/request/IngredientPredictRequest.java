package com.example.SmartRestaurant.dto.request;

import com.example.SmartRestaurant.common.enums.HistoryDataType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class IngredientPredictRequest {
    private Set<Long> ingredientIds;
    private HistoryDataType type;//chọn mô hình chạy từ ngày nào:1 tuần,1 tháng, năm
}
