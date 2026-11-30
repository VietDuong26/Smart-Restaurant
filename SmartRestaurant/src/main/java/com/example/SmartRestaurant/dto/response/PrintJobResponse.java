package com.example.SmartRestaurant.dto.response;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class PrintJobResponse {
    private Long id;
    private String type;
    private String contentData;
    private String printerSystemName;
}
