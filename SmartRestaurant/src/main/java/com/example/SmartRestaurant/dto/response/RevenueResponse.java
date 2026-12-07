package com.example.SmartRestaurant.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class RevenueResponse {
    private Long shopId;
    private String shopName;
    private BigDecimal cashRevenue;
    private BigDecimal bankingRevenue;
    private LocalDate fromDate;
    private LocalDate toDate;
}
