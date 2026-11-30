package com.example.SmartRestaurant.mapper;

import com.example.SmartRestaurant.dto.request.PrinterRequest;
import com.example.SmartRestaurant.dto.response.PrinterResponse;
import com.example.SmartRestaurant.dto.response.PrinterWithRuleResponse;
import com.example.SmartRestaurant.entity.PrinterEntity;
import org.springframework.stereotype.Component;

@Component
public class PrinterMapper {
    public PrinterEntity toEntity(PrinterRequest request) {
        PrinterEntity printer = PrinterEntity.builder()
                .name(request.getName())
                .type(request.getType())
                .build();
        switch (request.getType()) {
            case USB -> {
                printer.setSystemName(request.getSystemName());
            }
            case LAN -> {
                printer.setIpAddress(request.getIpAddress());
                printer.setPort(request.getPort());
            }
        }
        return printer;
    }

    public PrinterResponse toResponse(PrinterEntity printer) {
        return PrinterResponse.builder()
                .id(printer.getId())
                .name(printer.getName())
                .systemName(printer.getSystemName())
                .ipAddress(printer.getIpAddress())
                .port(printer.getPort())
                .type(printer.getType())
                .printerArea(printer.getArea())
                .createdAt(printer.getCreatedAt())
                .build();
    }
    public PrinterWithRuleResponse toResponseWithRule(PrinterEntity printer,
                                                      String ruleName) {
        return PrinterWithRuleResponse.builder()
                .id(printer.getId())
                .name(printer.getName())
                .systemName(printer.getSystemName())
                .ipAddress(printer.getIpAddress())
                .port(printer.getPort())
                .type(printer.getType())
                .ruleName(ruleName)
                .createdAt(printer.getCreatedAt())
                .build();
    }
}
