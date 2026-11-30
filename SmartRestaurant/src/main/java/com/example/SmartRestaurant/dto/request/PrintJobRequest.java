package com.example.SmartRestaurant.dto.request;

import com.example.SmartRestaurant.entity.HostDeviceEntity;
import com.example.SmartRestaurant.entity.PrintRuleEntity;
import com.example.SmartRestaurant.entity.PrinterEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PrintJobRequest {
    private PrintRuleEntity type;
    private String contentData;
    private HostDeviceEntity hostDevice;
    private PrinterEntity printer;
}
