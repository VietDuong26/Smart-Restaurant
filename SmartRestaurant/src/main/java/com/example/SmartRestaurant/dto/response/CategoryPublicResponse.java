package com.example.SmartRestaurant.dto.response;

import lombok.*;
import org.springframework.data.domain.Page;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class CategoryPublicResponse {
    private Long id;
    private String name;
    private String description;
    private Page<ProductResponse> products;
}
