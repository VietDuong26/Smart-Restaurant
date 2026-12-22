package com.example.SmartRestaurant.controller;

import com.example.SmartRestaurant.dto.request.PrinterRequest;
import com.example.SmartRestaurant.dto.response.ApiResponse;
import com.example.SmartRestaurant.dto.response.PrinterResponse;
import com.example.SmartRestaurant.service.printer.PrinterService;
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
@RequestMapping(URL + "/printer")
public class PrinterController {
    PrinterService service;

    @GetMapping("/host/{shopId}")
    @Operation(summary = "Tìm các máy in usb tại máy chủ hiện tại")
    @PreAuthorize("hasAuthority('PERM_PRINTER_ACTION')")
    public ResponseEntity<ApiResponse<String>> getAllByHostId(@PathVariable Long shopId) {
        return ResponseEntity.status(200).body(new ApiResponse<>(200,
                "Thành công",
                service.getAllSystemNameByShopId(shopId),
                LocalDateTime.now()));
    }

    @PostMapping("/{shopId}")
    @Operation(summary = "Đăng ký máy in nhiệt")
    @PreAuthorize("hasAuthority('PERM_PRINTER_ACTION')")
    public ResponseEntity<ApiResponse<PrinterResponse>> create(@PathVariable Long shopId, @RequestBody PrinterRequest request) {

        return ResponseEntity.status(201).body(new ApiResponse<>(201,
                "Thành công",
                service.create(request, shopId),
                LocalDateTime.now()));
    }

    @DeleteMapping("/{printerId}")
    @Operation(summary = "Xóa máy in nhiệt")
    @PreAuthorize("hasAuthority('PERM_PRINTER_ACTION')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long printerId) {
        service.deleteById(printerId);
        return ResponseEntity.status(200).body(new ApiResponse<>(200,
                "Thành công",
                null,
                LocalDateTime.now()));
    }

    @PostMapping("/{printerId}/test-print")
    @Operation(summary = "In thử")
    @PreAuthorize("hasAuthority('PERM_PRINTER_TEST_PRINT')")
    public ResponseEntity<ApiResponse<String>> testPrint(@PathVariable Long printerId,
                                                         @RequestParam Long printRuleId) {
        return ResponseEntity.status(200).body(new ApiResponse<>(200,
                "Thành công",
                service.testPrint(printerId,printRuleId),
                LocalDateTime.now()));
    }

    @GetMapping("/{shopId}")
    @Operation(summary = "Tìm các máy in theo shop")
    @PreAuthorize("hasAuthority('PERM_PRINTER_VIEW')")
    public ResponseEntity<ApiResponse<List<PrinterResponse>>> getAllByShopId(@PathVariable Long shopId) {
        return ResponseEntity.status(200).body(new ApiResponse<>(200,
                "Thành công",
                service.getAllByShopId(shopId),
                LocalDateTime.now()));
    }
}
