package com.example.SmartRestaurant.dto.response;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class DailySellingProductResponse {
    private Long productId;
    private String productName;
    private Integer saleQuantity;
}
