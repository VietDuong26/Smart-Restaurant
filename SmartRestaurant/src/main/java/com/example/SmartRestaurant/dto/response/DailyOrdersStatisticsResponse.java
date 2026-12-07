package com.example.SmartRestaurant.dto.response;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class DailyOrdersStatisticsResponse {
    private Integer pending;
    private Integer completed;
    private Integer cancelled;
}
