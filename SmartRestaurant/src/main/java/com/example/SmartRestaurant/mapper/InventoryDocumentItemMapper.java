package com.example.SmartRestaurant.mapper;

import com.example.SmartRestaurant.dto.response.InventoryDocumentItemResponse;
import com.example.SmartRestaurant.entity.InventoryDocumentItemEntity;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class InventoryDocumentItemMapper {
    IngredientMapper ingredientMapper;

    public InventoryDocumentItemResponse toResponse(InventoryDocumentItemEntity item){
        return InventoryDocumentItemResponse.builder()
                .id(item.getId())
                .quantity(item.getQuantity())
                .ingredient(ingredientMapper.toResponse(item.getIngredient()))
                .build();
    }
}
