package com.example.SmartRestaurant.service.printer;

import com.example.SmartRestaurant.dto.request.PrinterRequest;
import com.example.SmartRestaurant.dto.response.PrinterResponse;

import java.util.List;

public interface PrinterService {

    PrinterResponse create(PrinterRequest request, Long shopId);

    String getAllSystemNameByShopId(Long shopId);

    void deleteById(Long id);

    String testPrint(Long printerId,Long printRuleId);

    List<PrinterResponse> getAllByShopId(Long shopId);

}
