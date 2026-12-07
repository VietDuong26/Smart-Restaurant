package com.example.SmartRestaurant.dto.response;

import com.example.SmartRestaurant.common.enums.DashBoardReportType;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class DashBoardDataResponse<T> {
    private T t;
    private DashBoardReportType type;
}
