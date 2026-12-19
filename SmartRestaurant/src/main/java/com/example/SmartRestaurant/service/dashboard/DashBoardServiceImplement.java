package com.example.SmartRestaurant.service.dashboard;

import com.example.SmartRestaurant.common.enums.DashBoardReportType;
import com.example.SmartRestaurant.dto.request.DashBoardDataRequest;
import com.example.SmartRestaurant.dto.response.DashBoardDataResponse;
import com.example.SmartRestaurant.entity.ShopEntity;
import com.example.SmartRestaurant.exception.NotFoundException;
import com.example.SmartRestaurant.exception.ValidateException;
import com.example.SmartRestaurant.repository.ShopRepository;
import com.example.SmartRestaurant.repository.dashboard.DashBoardRepository;
import com.example.SmartRestaurant.service.authorization.AuthorizationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DashBoardServiceImplement implements DashBoardService {
    ShopRepository shopRepository;
    AuthorizationService authorizationService;
    DashBoardRepository dashBoardRepository;

    @Override
    public List<DashBoardDataResponse> overview(Long shopId, DashBoardDataRequest request) {
        ShopEntity shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new NotFoundException("Cửa hàng"));
        authorizationService.checkOwnerOrPermissionInShop(shop, "PERM_DASHBOARD_OVERVIEW");
        Set<DashBoardReportType> types = new HashSet<>(request.getTypes());
        if (types.size() != request.getTypes().size()) {
            throw new ValidateException("Có loại báo cáo bị trùng");
        }
        LocalDate fromDate = request.getFromDate();
        LocalDate toDate = request.getToDate();
        List<DashBoardDataResponse> responses = new ArrayList<>();
        for (DashBoardReportType type : types) {
            switch (type) {
                case DAILY_SALES_REVENUE -> {
                    responses.add(DashBoardDataResponse.builder()
                            .t(dashBoardRepository.getDailySalesRevenue(shopId, fromDate, fromDate.plusDays(1)))
                            .type(type)
                            .build());
                }
                case DAILY_SHOP_REVENUE_RANKING -> {
                    responses.add(DashBoardDataResponse.builder()
                            .t(dashBoardRepository.getDailyShopRevenueRanking(shop.getUser().getId(), fromDate, fromDate.plusDays(1)))
                            .type(type)
                            .build());
                }
                case DAILY_ATTENDANCE_STATISTICS -> {
                    responses.add(DashBoardDataResponse.builder()
                            .t(dashBoardRepository.getDailyAttendanceStatistics(shopId,fromDate))
                            .type(type)
                            .build());
                }
                case MONTHLY_SHOP_SALES_REPORT -> {
                    responses.add(DashBoardDataResponse.builder()
                            .t(dashBoardRepository.getDailySalesRevenue(shopId, fromDate, toDate))
                            .type(type)
                            .build());
                }
                case DAILY_INGREDIENT_CONSUMPTION -> {
                    responses.add(DashBoardDataResponse.builder()
                            .t(dashBoardRepository.getDailyIngredientConsumption(shopId, fromDate, fromDate.plusDays(1)))
                            .type(type)
                            .build());
                }
                case DAILY_ORDER_STATISTICS -> {
                    responses.add(DashBoardDataResponse.builder()
                            .t(dashBoardRepository.getDailyOrdersStatistics(shopId, fromDate, fromDate.plusDays(1)))
                            .type(type)
                            .build());
                }
                case DAILY_SELLING_PRODUCTS_RANKING -> {
                    responses.add(DashBoardDataResponse.builder()
                            .t(dashBoardRepository.getDailySellingProductsRanking(shopId, fromDate, fromDate.plusDays(1)))
                            .type(type)
                            .build());
                }
                case ORDER_ITEM_CANCELLATION_REPORT -> {
                    responses.add(DashBoardDataResponse.builder()
                            .t(dashBoardRepository.getOrderItemCancellationReport(shopId, fromDate, fromDate.plusDays(1)))
                            .type(type)
                            .build());
                }
                case LOW_STOCK_INGREDIENTS -> {
                    responses.add(DashBoardDataResponse.builder()
                            .t(dashBoardRepository.getLowStockIngredients(shopId))
                            .type(type)
                            .build());

                }
                default -> throw new NotFoundException("Loại báo cáo");
            }
        }
        return responses;
    }

    @Override
    public List<DashBoardDataResponse> overviewAdmin(DashBoardDataRequest request) {

        Set<DashBoardReportType> types = new HashSet<>(request.getTypes());
        if (types.size() != request.getTypes().size()) {
            throw new ValidateException("Có loại báo cáo bị trùng");
        }
        List<DashBoardDataResponse> responses = new ArrayList<>();
        for (DashBoardReportType type : types) {
            switch (type) {
                case SYSTEM_STATISTICS -> {
                    responses.add(DashBoardDataResponse.builder()
                            .t(dashBoardRepository.getSystemStatistics())
                            .type(type)
                            .build());
                }
                default -> throw new NotFoundException("Loại báo cáo");
            }
        }
        return responses;
    }
}
