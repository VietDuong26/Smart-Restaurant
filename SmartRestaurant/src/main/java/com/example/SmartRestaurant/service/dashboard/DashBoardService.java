package com.example.SmartRestaurant.service.dashboard;

import com.example.SmartRestaurant.dto.request.DashBoardDataRequest;
import com.example.SmartRestaurant.dto.response.DashBoardDataResponse;

import java.util.List;

public interface DashBoardService {
    List<DashBoardDataResponse> overview(Long shopId, DashBoardDataRequest request);

    List<DashBoardDataResponse> overviewAdmin(DashBoardDataRequest request);

}
