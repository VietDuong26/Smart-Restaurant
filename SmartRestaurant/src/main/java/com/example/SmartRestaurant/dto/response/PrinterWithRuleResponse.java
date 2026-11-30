package com.example.SmartRestaurant.dto.response;

import com.example.SmartRestaurant.common.enums.ConnectionType;
import lombok.*;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class PrinterWithRuleResponse {
    private Long id;
    private String name;
    private String systemName;
    private String ipAddress;
    private Integer port;
    private ConnectionType type;
    private String ruleName;
    private LocalDateTime createdAt;
}
