package com.example.SmartRestaurant.mapper;

import com.example.SmartRestaurant.dto.request.InventoryDocumentRequest;
import com.example.SmartRestaurant.dto.response.InventoryDocumentResponse;
import com.example.SmartRestaurant.entity.InventoryDocumentEntity;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class InventoryDocumentMapper {
    InventoryDocumentItemMapper inventoryDocumentItemMapper;

    public InventoryDocumentEntity toEntity(InventoryDocumentRequest request) {
        return InventoryDocumentEntity.builder()
                .note(request.getNote())
                .type(request.getType())
                .build();
    }

    public InventoryDocumentResponse toResponse(InventoryDocumentEntity entity) {
        return InventoryDocumentResponse.builder()
                .id(entity.getId())
                .type(entity.getType())
                .rejectReason(entity.getRejectReason())
                .note(entity.getNote())
                .createdAt(entity.getCreatedAt())
                .status(entity.getStatus())
                .createdByName(entity.getCreatedBy().getName())
                .reviewedBy(entity.getReviewedBy() == null
                        ? null
                        : entity.getReviewedBy().getName())
                .reviewedAt(entity.getReviewedAt())
                .inventoryDocumentItems(entity.getItems().stream()
                        .map(x->inventoryDocumentItemMapper.toResponse(x))
                        .collect(Collectors.toList())
                )
                .build();
    }

}
