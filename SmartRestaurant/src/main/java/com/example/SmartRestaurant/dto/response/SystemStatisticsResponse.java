package com.example.SmartRestaurant.dto.response;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class SystemStatisticsResponse {
    private int totalUsers;
    private int totalShops;
}
