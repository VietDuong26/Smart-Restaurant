package com.example.SmartRestaurant.validator;

import com.example.SmartRestaurant.dto.request.PrinterRequest;
import com.example.SmartRestaurant.exception.ValidateException;

public final class PrinterValidator {
    public static void validateRequest(PrinterRequest request) {
        if (request.getName() == null || request.getName().isBlank()) {
            throw new ValidateException("Tên máy in không được để trống");
        }
        if (request.getType() == null) {
            throw new ValidateException("Loại kết nối không được bỏ trống");
        }
        if (request.getPrinterAreaId() == null || request.getPrinterAreaId() <= 0) {
            throw new ValidateException("Khu vực máy in không hợp lệ");
        }
        switch (request.getType()) {
            case USB -> {
                if (request.getSystemName() == null || request.getSystemName().isBlank()) {
                    throw new ValidateException("Tên máy in trong hệ thống không được trống");
                }
            }
            case LAN -> {
                if (request.getIpAddress() == null || request.getIpAddress().isBlank()) {
                    throw new ValidateException("Địa chỉ ip không được bỏ trống");
                }
                if (request.getPort() == null || request.getPort() < 0 || request.getPort() > 65535) {
                    throw new ValidateException("Cổng không hợp lệ");
                }
            }
        }
    }
}
