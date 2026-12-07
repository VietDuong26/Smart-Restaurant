package com.example.SmartRestaurant.controller;

import com.example.SmartRestaurant.dto.request.DashBoardDataRequest;
import com.example.SmartRestaurant.dto.response.ApiResponse;
import com.example.SmartRestaurant.dto.response.DashBoardDataResponse;
import com.example.SmartRestaurant.service.dashboard.DashBoardService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

import static com.example.SmartRestaurant.common.Constant.URL;

@RestController
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequestMapping(URL + "/dashboard")
public class DashBoardController {
    DashBoardService service;

    @PostMapping("/overview/{shopId}")
    @Operation(summary = "Báo cáo")
    @PreAuthorize("hasAuthority('PERM_DASHBOARD_OVERVIEW')")
    ResponseEntity<ApiResponse<List<DashBoardDataResponse>>> overview(
            @PathVariable Long shopId,
            @RequestBody DashBoardDataRequest request
    ) {
        return ResponseEntity.status(200).body(new ApiResponse<>(
                200,
                "Thành công",
                service.overview(shopId,request),
                LocalDateTime.now()
        ));
    }
}
