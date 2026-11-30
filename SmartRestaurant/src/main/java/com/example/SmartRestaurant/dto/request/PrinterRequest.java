package com.example.SmartRestaurant.dto.request;

import com.example.SmartRestaurant.common.enums.ConnectionType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PrinterRequest {
    private String name;
    //usb
    private String systemName;
    //wifi-lan
    private String ipAddress;
    private Integer port;
    private ConnectionType type;
    private Long printerAreaId;
}
