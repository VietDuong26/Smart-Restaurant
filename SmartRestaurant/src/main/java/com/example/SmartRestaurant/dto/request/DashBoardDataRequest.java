package com.example.SmartRestaurant.dto.request;

import com.example.SmartRestaurant.common.enums.DashBoardReportType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DashBoardDataRequest {
    private List<DashBoardReportType> types;
    private LocalDate fromDate;
    private LocalDate toDate;
}
