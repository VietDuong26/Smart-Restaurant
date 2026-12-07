package com.example.SmartRestaurant.dto.response;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class DailyAttendanceStatisticsResponse {
  private Integer lateCount;
  private Integer earlyLeaveCount;
  private Integer validCount;
}
