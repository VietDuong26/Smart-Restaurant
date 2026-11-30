package com.example.SmartRestaurant.util;

import com.example.SmartRestaurant.dto.response.OrderItemResponse;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;


public final class PrintJobUtil {
    public static String generateReceiptContentData(
            String printRuleType,
            String shopName,
            String phoneNumber,
            String shopAddress,
            Long orderId,
            String tableName,
            String areaName,
            LocalDateTime createdAt,
            Integer totalItems,
            BigDecimal totalAmount,
            String paymentMethod,
            List<OrderItemResponse> items) {
        String data = "{" +
                "\"printRuleType\":\"" + printRuleType + "\"," +
                "\"shopName\":\"" + shopName + "\"," +
                "\"phoneNumber\":\"" + phoneNumber + "\"," +
                "\"shopAddress\":\"" + shopAddress + "\"," +
                "\"orderId\":" + orderId + "," +
                "\"tableName\":\"" + tableName + "\"," +
                "\"areaName\":\"" + areaName + "\"," +
                "\"createdAt\":\"" + createdAt + "\"," +
                "\"totalItems\":" + totalItems + "," +
                "\"totalAmount\":" + totalAmount + "," +
                "\"paymentMethod\":\"" + paymentMethod + "\"," +
                "\"items\":[";

        for (int i = 0; i < items.size(); i++) {
            OrderItemResponse item = items.get(i);

            data += "{" +
                    "\"productName\":\"" + item.getProductName() + "\"," +
                    "\"price\":" + item.getPrice() + "," +
                    "\"quantity\":" + item.getQuantity() + "," +
                    "\"totalPrice\":" + item.getTotalPrice() +
                    "}";

            if (i < items.size() - 1) {
                data += ",";
            }
        }

        data += "]}";

        return data;
    }

    public static String generateKitchenOrderContentData(
            String printRuleType,
            String tableName,
            String areaName,
            String userName,
            String createdAt,
            List<OrderItemResponse> items,
            Integer totalItems
    ) {
        String data = "{" +
                "\"printRuleType\":\"" + printRuleType + "\"," +
                "\"tableName\":\"" + tableName + "\"," +
                "\"areaName\":\"" + areaName + "\"," +
                "\"userName\":\"" + userName + "\"," +
                "\"createdAt\":\"" + createdAt + "\"," +
                "\"totalItems\":\"" + totalItems + "\"," +
                "\"items\":[";

        for (int i = 0; i < items.size(); i++) {
            OrderItemResponse item = items.get(i);

            data += "{" +
                    "\"productName\":\"" + item.getProductName() + "\"," +
                    "\"price\":" + item.getPrice() + "," +
                    "\"quantity\":" + item.getQuantity() + "," +
                    "\"totalPrice\":" + item.getTotalPrice() + "," +
                    "\"note\":\"" + item.getNote() + "\"" +
                    "}";

            if (i < items.size() - 1) {
                data += ",";
            }
        }

        data += "]}";

        return data;
    }
}
