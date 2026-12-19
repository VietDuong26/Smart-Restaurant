package com.example.SmartRestaurant.repository.dashboard;


import com.example.SmartRestaurant.dto.projection.IngredientPredictionDTO;
import com.example.SmartRestaurant.dto.projection.IngredientTrainingDatasetDTO;
import com.example.SmartRestaurant.dto.response.*;

import java.time.LocalDate;
import java.util.List;

public interface DashBoardRepository {
    RevenueResponse getDailySalesRevenue(Long shopId, LocalDate fromDate,LocalDate toDate);
    List<RevenueResponse> getDailyShopRevenueRanking(Long userId,LocalDate fromDate,LocalDate toDate);

    DailyAttendanceStatisticsResponse getDailyAttendanceStatistics(Long shopId, LocalDate fromDate);

    List<DailyIngredientConsumptionResponse> getDailyIngredientConsumption(Long shopId, LocalDate fromDate, LocalDate toDate);

    List<DailySellingProductResponse> getDailySellingProductsRanking(Long shopId, LocalDate fromDate, LocalDate toDate);

    List<OrderItemCancellationResponse> getOrderItemCancellationReport(Long shopId, LocalDate fromDate, LocalDate toDate);

    List<LowStockIngredientResponse> getLowStockIngredients(Long shopId);

    DailyOrdersStatisticsResponse  getDailyOrdersStatistics(Long shopId, LocalDate fromDate, LocalDate toDate);

    List<IngredientTrainingDatasetDTO> getTrainingDataset(Long shopId, LocalDate fromDate, LocalDate toDate, Long ingredientId);

    IngredientPredictionDTO getPredictionData(Long shopId, LocalDate date, Long ingredientId);
    //ADMIN
    SystemStatisticsResponse getSystemStatistics();

}
