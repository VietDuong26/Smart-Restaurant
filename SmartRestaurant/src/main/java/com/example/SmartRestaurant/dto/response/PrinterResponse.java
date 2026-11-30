package com.example.SmartRestaurant.dto.response;

import com.example.SmartRestaurant.common.enums.ConnectionType;
import com.example.SmartRestaurant.entity.PrinterAreaEntity;
import lombok.*;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class PrinterResponse {
    private Long id;
    private String name;
    private String systemName;
    private String ipAddress;
    private Integer port;
    private ConnectionType type;
    private PrinterAreaEntity printerArea;
    private LocalDateTime createdAt;
}
